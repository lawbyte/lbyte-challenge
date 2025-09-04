"""
Device Manager Module
Handles dynamic device connections with authentication for the POC-Tester platform.
"""

import os
from lamda.client import Device
from config import Config

# Global device connection that will be updated dynamically
_device = None

def get_device_connection():
    """Get device connection with dynamic port"""
    global _device
    try:
        # Read lamda port from device container
        port_file = '/app/credentials/lamda_port.txt'
        if os.path.exists(port_file):
            with open(port_file, 'r') as f:
                port = f.read().strip()
                # Use the dynamic port for connection within Docker network
                _device = Device(Config.ADB_HOST, port=int(port))
                return _device
        else:
            # Fallback to default connection
            _device = Device(Config.ADB_HOST)
            return _device
    except Exception as e:
        print(f"Error getting device connection: {e}")
        _device = Device(Config.ADB_HOST)
        return _device

def refresh_device_connection():
    """Refresh device connection with latest credentials"""
    global _device
    _device = get_device_connection()
    return _device

def get_device():
    """Get the current device connection"""
    global _device
    if _device is None:
        _device = get_device_connection()
    return _device
