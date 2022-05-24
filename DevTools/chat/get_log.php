<?php
    $logFile = __DIR__."/logfile.txt";
    if (file_exists($logFile)) {
        echo file_get_contents($logFile);
    } else {
        echo "No logs";
    }