#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Flask应用 - 包含命令注入漏洞的测试应用
"""

from flask import Flask, request, jsonify
import os

app = Flask(__name__)

@app.route('/execute', methods=['POST'])
def execute_command():
    """
    命令注入漏洞示例
    用户输入直接传递给os.system()执行
    """
    # 从Flask.request获取用户输入 - 分步赋值避免链式调用
    request_json = request.json
    user_command = request_json.get('command', '')
    
    # 直接执行用户输入的命令 - 命令注入漏洞
    result = os.system(user_command)
    
    return jsonify({
        'status': 'success',
        'result_code': result,
        'command_executed': user_command
    })

@app.route('/ping', methods=['GET'])
def ping_host():
    """
    另一个命令注入漏洞示例
    通过URL参数传递主机地址
    """
    # 分步获取请求参数
    request_args = request.args
    host = request_args.get('host', 'localhost')
    
    # 直接拼接用户输入到命令中 - 命令注入漏洞
    command = f"ping -c 4 {host}"
    result = os.system(command)
    
    return jsonify({
        'status': 'success',
        'command': command,
        'result_code': result
    })

@app.route('/safe_execute', methods=['POST'])
def safe_execute_command():
    """
    安全版本 - 使用白名单验证
    """
    allowed_commands = ['ls', 'pwd', 'whoami']
    
    # 分步获取请求参数
    request_json = request.json
    user_command = request_json.get('command', '')
    
    if user_command not in allowed_commands:
        return jsonify({'error': 'Command not allowed'}), 400
    
    result = os.system(user_command)
    return jsonify({
        'status': 'success',
        'result_code': result
    })

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)