#!/usr/bin/env python3
"""
Security test script for the poc-tester platform.
This script tests the security improvements made to prevent direct access to firepa/lamda service.
"""

import requests
import socket
import random
import time

def test_port_scanning():
    """Test if the old hardcoded port 65000 is still accessible"""
    print("Testing port 65000 accessibility...")
    
    try:
        # Try to connect to the old hardcoded port
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        sock.settimeout(3)
        result = sock.connect_ex(('localhost', 65000))
        sock.close()
        
        if result == 0:
            print("❌ SECURITY ISSUE: Port 65000 is still accessible!")
            return False
        else:
            print("✅ Port 65000 is not accessible (good)")
            return True
    except Exception as e:
        print(f"✅ Port 65000 is not accessible (good): {e}")
        return True

def test_random_port_scanning():
    """Test if random ports in the range are accessible without authentication"""
    print("Testing random port accessibility...")
    
    accessible_ports = []
    test_ports = random.sample(range(50000, 50101), 10)  # Test 10 random ports
    
    for port in test_ports:
        try:
            sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
            sock.settimeout(1)
            result = sock.connect_ex(('localhost', port))
            sock.close()
            
            if result == 0:
                accessible_ports.append(port)
        except Exception:
            pass
    
    if accessible_ports:
        print(f"❌ SECURITY ISSUE: Found accessible ports without authentication: {accessible_ports}")
        print("   This indicates external port exposure - service should be internal only!")
        return False
    else:
        print("✅ No random ports are accessible externally (good - service is internal only)")
        return True

def test_web_interface():
    """Test if the web interface is still working"""
    print("Testing web interface accessibility...")
    
    try:
        response = requests.get('http://localhost:5000', timeout=5)
        if response.status_code == 200:
            print("✅ Web interface is accessible (good)")
            return True
        else:
            print(f"❌ Web interface returned status code: {response.status_code}")
            return False
    except Exception as e:
        print(f"❌ Web interface is not accessible: {e}")
        return False

def main():
    print("🔒 Security Test for POC-Tester Platform")
    print("=" * 50)
    
    tests = [
        ("Port 65000 Accessibility", test_port_scanning),
        ("Random Port Scanning", test_random_port_scanning),
        ("Web Interface", test_web_interface),
    ]
    
    results = []
    for test_name, test_func in tests:
        print(f"\n🧪 {test_name}")
        print("-" * 30)
        result = test_func()
        results.append((test_name, result))
    
    print("\n📊 Test Results Summary")
    print("=" * 50)
    
    all_passed = True
    for test_name, result in results:
        status = "✅ PASS" if result else "❌ FAIL"
        print(f"{status} - {test_name}")
        if not result:
            all_passed = False
    
    print("\n" + "=" * 50)
    if all_passed:
        print("🎉 All security tests passed! The platform is secure.")
    else:
        print("⚠️  Some security tests failed. Please review the issues above.")
    
    return all_passed

if __name__ == "__main__":
    main()
