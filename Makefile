APPLICATION_ID = com.grofers.customerapp
APPLICATION_ID_STAGING = com.grofers.customerapp.staging
LIT_APPLICATION_ID = com.grofers.customerapp.lit
LIT_APPLICATION_ID_STAGING = com.grofers.customerapp.lit.staging

RUN_COMMAND = adb shell am start -n $(APPLICATION_ID)/com.grofers.customerapp.ui.screens.home.HomeActivity
RUN_COMMAND_STAGING = adb shell am start -n $(APPLICATION_ID_STAGING)/com.grofers.customerapp.ui.screens.home.HomeActivity

CODEARTIFACT_COMMAND = aws codeartifact get-authorization-token --domain zartifacts --domain-owner 406086765721 --duration-seconds 43200 --query authorizationToken --output text
CODEARTIFACT_EXPORT_COMMAND = echo "export CODEARTIFACT_AUTH_TOKEN=`$(CODEARTIFACT_COMMAND)`" >> ~/.zshrc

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
else ifeq ($(variant), iLR)
    run_command=$(RUN_COMMAND)
else ifeq ($(variant), iDR)
    run_command=$(RUN_COMMAND)
else ifeq ($(variant), iIR)
    run_command=$(RUN_COMMAND)
else
	run_command=$(RUN_COMMAND_STAGING)
endif

aws:
	sed -i '' '/export CODEARTIFACT_AUTH_TOKEN=.*/d' ~/.zshrc
	$(CODEARTIFACT_EXPORT_COMMAND)

clean:
	./gradlew $(OFFLINE_TOKEN) clean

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