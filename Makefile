APPLICATION_ID = com.grofers.customerapp
APPLICATION_ID_STAGING = com.grofers.customerapp.staging
LIT_APPLICATION_ID = com.grofers.customerapp.lit
LIT_APPLICATION_ID_STAGING = com.grofers.customerapp.lit.staging

RUN_COMMAND = adb shell am start -n $(APPLICATION_ID)/com.grofers.customerapp.ui.screens.splash.SplashActivity
RUN_COMMAND_STAGING = adb shell am start -n $(APPLICATION_ID_STAGING)/com.grofers.customerapp.ui.screens.splash.SplashActivity

offline?=true
variant?=iDD

ifeq ($(offline), true)
	OFFLINE_TOKEN= --offline
endif

ifeq ($(variant), iLR)
	APPLICATION_ID=$(LIT_APPLICATION_ID)
else ifeq ($(variant), iLD)
    APPLICATION_ID_STAGING=$(LIT_APPLICATION_ID_STAGING)
endif

ifeq ($(variant), iNR)
	run_command=$(RUN_COMMAND)
else ifeq ($(variant), iBR)
    run_command=$(RUN_COMMAND)
else ifeq ($(variant), iLR)
    run_command=$(RUN_COMMAND)
else ifeq ($(variant), iDR)
    run_command=$(RUN_COMMAND)
else ifeq ($(variant), iIR)
    run_command=$(RUN_COMMAND)
else
	run_command=$(RUN_COMMAND_STAGING)
endif


clean:
	./gradlew $(OFFLINE_TOKEN) clean

assemble:
	./gradlew $(OFFLINE_TOKEN) $(variant)

install:
	./gradlew $(OFFLINE_TOKEN) $(variant) && $(run_command)

uninstall_main:
	adb uninstall $(APPLICATION_ID)

uninstall_staging:
	adb uninstall $(APPLICATION_ID_STAGING)

clear_main:
	adb shell pm clear $(APPLICATION_ID)

clear_staging:
	adb shell pm clear $(APPLICATION_ID_STAGING)

open_main:
	$(RUN_COMMAND)

open_staging:
	$(RUN_COMMAND_STAGING)
