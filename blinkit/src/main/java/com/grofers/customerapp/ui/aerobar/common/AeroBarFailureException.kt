package com.grofers.customerapp.ui.aerobar.common

//
// Created by Jinosh  on 20/01/21.
// Copyright (c) 2021 Zomato Media Pvt. Ltd . All rights reserved.
//
// use when you want to log any aerobar related exceptions or failures.
class AeroBarFailureException(error: Throwable, message: String? = ""): Exception(message, error)
