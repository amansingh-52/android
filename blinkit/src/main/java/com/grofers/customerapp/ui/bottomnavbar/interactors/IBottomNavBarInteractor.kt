package com.grofers.customerapp.ui.bottomnavbar.interactors

interface IBottomNavBarInteractor : IBottomNavBarHeightInteractor {
    fun showBottomNavBar()
    fun hideBottomNavBar()
    
    /**
     * @param offset percentage of Y offset
     * 0 <= offset <= 1
     */
    fun setBottomNavBarOffset(offset: Float)
}
