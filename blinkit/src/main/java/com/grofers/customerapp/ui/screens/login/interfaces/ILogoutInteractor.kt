package com.grofers.customerapp.ui.screens.login.interfaces

import com.grofers.customerapp.common.models.application.FetchConfigState

/**
 * Created by Karan Gourisaria on 28/06/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
interface ILogoutInteractor {
    fun onLogoutSuccessful(fetchConfigState: FetchConfigState)
}