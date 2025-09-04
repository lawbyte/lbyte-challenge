from typing import Callable
from type import Status
from config import Config
from device_manager import get_device

from lamda.client import *
from lamda.const import *

import time

PACKAGE_NAME = "com.lbyte.notes"
CHALLENGE_NAME = "Notes"
TIMEOUT = 60 * 5

# Get device connection with dynamic port and authentication
device = get_device()

def start_app():
    vuln_app = device.application(PACKAGE_NAME)
    vuln_app.start()
    return vuln_app

def stop_if_running():
    running_apps = device.enumerate_running_processes()
    for app in running_apps:
        if app.packages[0] == PACKAGE_NAME:
            device.application(app.packages[0]).stop()
    device.execute_script(f'pkill {PACKAGE_NAME}')

def callback(poc_app, update_status):
    update_status(Status.RUNNING_CHALLENGE)
    stop_if_running()
    
    # Start the Notes app
    start_app()
    
    # Wait a bit for the app to initialize
    time.sleep(5)
    
    update_status(Status.RUNNING_POC)
    
    # Start the solver app
    poc_app.start()
    
    # Wait for the solver to complete
    time.sleep(10)