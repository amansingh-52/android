package com.grofers.customerapp.ui.component.bottomnavigationbar


interface BottomNavigationBarInteractor : IBottomNavigationBarHelper {
    fun showBottomNavigationBar()
    fun hideBottomNavigationBar()

    /**
     * @param offset percentage of Y offset
     * 0 <= offset <= 1
     */
    fun setBottomNavigationBarOffset(offset: Float)
}
