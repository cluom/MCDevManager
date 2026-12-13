package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.repository.PeSettlements
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.domain.main.ProfitMonth
import com.lemon.mcdevmanagermp.ui.pages.incomeDetail.IncomeDetailState
import com.lemon.mcdevmanagermp.ui.pages.incomeDetail.selectPeriod
import com.lemon.mcdevmanagermp.utils.calculateProfit
import kotlin.test.*

class EcoFeeMonthIsolationTest {
    private val october = ProfitMonth(2026, 10)
    private val september = ProfitMonth(2026, 9)
    private val flow = calculateProfit(mapOf("a" to 20000.0, "b" to 5000.0))
    private val octoberBill = IncomeVO(dataMonth="202610", income="151.25", playPlanIncome="20.00")
    private val septemberBill = IncomeVO(dataMonth="202609", income="80.00")

    @Test fun repeatedCachedMonthSwitchesAlwaysPairSameMonth() {
        var state = IncomeDetailState(september, flow, settlement=septemberBill, isSettlementLoading=false)
        repeat(50) {
            state = state.selectPeriod(october, flow, PeSettlements(listOf(septemberBill, octoberBill)))
            assertEquals(octoberBill, state.settlement)
            state = state.selectPeriod(september, flow, PeSettlements(listOf(septemberBill, octoberBill)))
            assertEquals(septemberBill, state.settlement)
        }
    }
    @Test fun loadingClearsOldBillAndDoesNotReuseAmbiguousOrOtherPlatformBill() {
        val old = IncomeDetailState(september, flow, settlement=septemberBill)
        val loading = old.selectPeriod(october, null, null)
        assertNull(loading.settlement)
        assertTrue(loading.isLoading)
        assertTrue(loading.isSettlementLoading)
        assertNull(old.selectPeriod(october, flow, PeSettlements(listOf(octoberBill, octoberBill))).settlement)
        assertNull(old.selectPeriod(october, flow, PeSettlements(listOf(octoberBill.copy(platform="pc")))).settlement)
    }
}
