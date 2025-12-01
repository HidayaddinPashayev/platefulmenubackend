package com.Plateful.Plateful.modules.admin.application;

import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.TableSummaryDTO;
import com.Plateful.Plateful.dto.WaiterSummaryDTO;

import java.util.List;

public interface AdminDashboardDataService {

    BranchSummaryDTO getMyBranch();

    List<TableSummaryDTO> getMyTables();

    List<WaiterSummaryDTO> getMyWaiters();

    List<MenuItemSummaryDTO> getRestaurantMenu();
}

