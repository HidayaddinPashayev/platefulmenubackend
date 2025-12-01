package com.Plateful.Plateful.modules.branch.infra.firebase;

import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Repository
public class FirebaseBranchRepositoryAdapter extends AbstractFirebaseRepository implements BranchRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(FirebaseBranchRepositoryAdapter.class);

    @Autowired
    public FirebaseBranchRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<Branch> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        Optional<Branch> fromRoot = getOnce(db().child("branches").child(String.valueOf(id)), Branch.class);
        if (fromRoot.isPresent()) {
            return fromRoot;
        }
        return fetchAllBranchesFromRestaurants().stream()
                .filter(branch -> id.equals(branch.getId()))
                .findFirst();
    }

    @Override
    public List<Branch> findByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            return List.of();
        }
        List<Branch> rootMatches = fetchBranchesFromPath(db().child("branches"), null).stream()
                .filter(branch -> restaurantId.equals(branch.getRestaurantId()))
                .collect(Collectors.toList());
        List<Branch> nestedMatches = fetchBranchesFromPath(
                db().child("restaurants").child(String.valueOf(restaurantId)).child("branches"),
                restaurantId);
        return mergeBranches(rootMatches, nestedMatches);
    }

    @Override
    public List<Branch> findByAdminUserId(Long adminUserId) {
        if (adminUserId == null) {
            return List.of();
        }
        return findAll().stream()
                .filter(b -> adminUserId.equals(b.getAdminUserId()))
                .collect(Collectors.toList());
    }

    @Override
    public Branch save(Branch branch) {
        Branch normalized = ensureBranchIdentity(branch);
        // Persist under canonical collection
        setValue("branches/" + normalized.getId(), normalized);
        // Maintain nested copy under restaurant for compatibility
        if (normalized.getRestaurantId() != null) {
            setValue("restaurants/" + normalized.getRestaurantId() + "/branches/" + normalized.getId(), normalized);
        }
        log.debug("Persisted branch {} for restaurant {}", normalized.getId(), normalized.getRestaurantId());
        return normalized;
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }
        Optional<Branch> existing = findById(id);
        setValue("branches/" + id, null);
        existing.ifPresent(branch -> {
            if (branch.getRestaurantId() != null) {
                setValue("restaurants/" + branch.getRestaurantId() + "/branches/" + id, null);
            }
        });
        log.debug("Deleted branch {}", id);
    }

    @Override
    public List<Branch> findAll() {
        List<Branch> rootBranches = fetchBranchesFromPath(db().child("branches"), null);
        List<Branch> nestedBranches = fetchAllBranchesFromRestaurants();
        return mergeBranches(rootBranches, nestedBranches);
    }

    private Branch ensureBranchIdentity(Branch branch) {
        if (branch.getId() == null) {
            branch.setId(newId());
        }
        return branch;
    }

    private List<Branch> mergeBranches(List<Branch> primary, List<Branch> secondary) {
        Map<Long, Branch> merged = new LinkedHashMap<>();
        for (Branch branch : primary) {
            Branch normalized = ensureBranchIdentity(branch);
            merged.put(normalized.getId(), normalized);
        }
        for (Branch branch : secondary) {
            Branch normalized = ensureBranchIdentity(branch);
            Branch previous = merged.put(normalized.getId(), normalized);
            if (previous == null) {
                // Synchronize nested-only branches into canonical collection for future fast lookups
                setValue("branches/" + normalized.getId(), normalized);
            }
        }
        return new ArrayList<>(merged.values());
    }

    private List<Branch> fetchBranchesFromPath(DatabaseReference ref, Long fallbackRestaurantId) {
        final CountDownLatch latch = new CountDownLatch(1);
        final List<Branch> branches = new ArrayList<>();
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Branch branch = child.getValue(Branch.class);
                        if (branch == null) {
                            continue;
                        }
                        if (branch.getId() == null) {
                            branch.setId(safeIdFromKey(child.getKey()));
                        }
                        if (branch.getRestaurantId() == null && fallbackRestaurantId != null) {
                            branch.setRestaurantId(fallbackRestaurantId);
                        }
                        branches.add(branch);
                    }
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                log.warn("Firebase branch fetch cancelled at {}: {}", ref.getPath().toString(), error.getMessage());
                latch.countDown();
            }
        });
        awaitLatch(latch, "branches@" + ref.getPath().toString());
        return branches;
    }

    private List<Branch> fetchAllBranchesFromRestaurants() {
        final CountDownLatch latch = new CountDownLatch(1);
        final List<Branch> branches = new ArrayList<>();
        db().child("restaurants").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot restaurant : snapshot.getChildren()) {
                        Long restaurantId = safeIdFromKey(restaurant.getKey());
                        DataSnapshot branchesSnapshot = restaurant.child("branches");
                        if (branchesSnapshot.exists()) {
                            for (DataSnapshot branchSnapshot : branchesSnapshot.getChildren()) {
                                Branch branch = branchSnapshot.getValue(Branch.class);
                                if (branch == null) {
                                    continue;
                                }
                                if (branch.getId() == null) {
                                    branch.setId(safeIdFromKey(branchSnapshot.getKey()));
                                }
                                if (branch.getRestaurantId() == null) {
                                    branch.setRestaurantId(restaurantId);
                                }
                                branches.add(branch);
                            }
                        }
                    }
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                log.warn("Firebase restaurants fetch cancelled: {}", error.getMessage());
                latch.countDown();
            }
        });
        awaitLatch(latch, "restaurants.*.branches");
        return branches;
    }

    private void awaitLatch(CountDownLatch latch, String context) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                log.warn("Timed out waiting for Firebase read {}", context);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for Firebase read {}", context);
        }
    }

    private Long safeIdFromKey(String key) {
        if (key == null) {
            Long generated = newId();
            log.debug("Generated synthetic branch id {}", generated);
            return generated;
        }
        try {
            return Long.valueOf(key);
        } catch (NumberFormatException ex) {
            Long generated = newId();
            log.debug("Non-numeric Firebase key '{}' -> generated id {}", key, generated);
            return generated;
        }
    }
}

