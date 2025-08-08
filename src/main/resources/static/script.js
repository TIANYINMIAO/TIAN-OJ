document.addEventListener('DOMContentLoaded', function() {
    // API基础URL - 修改为新的认证接口
    const API_BASE_URL = '/auth';

    // 切换登录和注册表单
    const tabs = document.querySelectorAll('.tab');
    const forms = document.querySelectorAll('.form');

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const target = tab.dataset.tab;

            // 更新标签状态
            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');

            // 更新表单显示
            forms.forEach(form => form.classList.remove('active'));
            if (target === 'login') {
                document.getElementById('loginForm').classList.add('active');
            } else {
                document.getElementById('registerForm').classList.add('active');
            }
        });
    });

    // 登录表单提交
    const loginForm = document.getElementById('loginForm');
    loginForm.addEventListener('submit', async function(e) {
        e.preventDefault();

        // 获取表单数据
        const identifier = document.getElementById('loginIdentifier').value.trim();
        const password = document.getElementById('loginPassword').value.trim();
        const userType = document.getElementById('userType').value;
        const rememberMe = document.getElementById('rememberMe').checked;

        // 表单验证
        if (!identifier) {
            showError('loginIdentifier', '请输入登录账号');
            return;
        }

        if (!password) {
            showError('loginPassword', '请输入密码');
            return;
        }

        if (!userType) {
            showError('userType', '请选择用户类型');
            return;
        }

        // 显示加载状态
        const submitBtn = loginForm.querySelector('.submit-btn');
        const originalText = submitBtn.textContent;
        submitBtn.textContent = '登录中...';
        submitBtn.disabled = true;

        try {
            // 发送登录请求
            const response = await fetch(`${API_BASE_URL}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    identifier: identifier,
                    password: password,
                    userType: userType
                })
            });

            const result = await response.json();

            if (response.ok && result.code === 1) {
                // 登录成功
                showSuccess('登录成功！');

                // 保存用户信息到localStorage
                const userInfo = {
                    identifier: identifier,
                    userType: userType,
                    name: result.data?.name || identifier,
                    rememberMe: rememberMe
                };
                localStorage.setItem('userInfo', JSON.stringify(userInfo));

                // 保存token
                if (result.data && result.data.token) {
                    localStorage.setItem('token', result.data.token);
                }

                // 跳转到仪表板
                setTimeout(() => {
                    // 修复：将 result.code === 200 改为 result.code === 1
                    if (result.code === 1) {
                        // 存储用户信息
                        localStorage.setItem('token', result.data.token);
                        localStorage.setItem('userInfo', JSON.stringify(result.data));
                        
                        // 根据用户类型跳转
                        if (userType === 'ADMIN') {
                            window.location.href = 'admin-dashboard.html';
                        } else {
                            window.location.href = 'dashboard.html';
                        }
                    }
                }, 1500);

            } else {
                // 登录失败
                showError('loginPassword', result.msg || '登录失败，请检查账号和密码');
            }

        } catch (error) {
            console.error('登录请求失败:', error);
            showError('loginPassword', '网络错误，请稍后重试');
        } finally {
            // 恢复按钮状态
            submitBtn.textContent = originalText;
            submitBtn.disabled = false;
        }
    });

    // 注册表单提交
    // 注册表单提交
    const registerForm = document.getElementById('registerForm');
    registerForm.addEventListener('submit', async function(e) {
        e.preventDefault();
    
        // 获取表单数据
        const studentId = document.getElementById('registerStudentId').value.trim();
        const name = document.getElementById('registerName').value.trim();
        const password = document.getElementById('registerPassword').value.trim();
        const confirmPassword = document.getElementById('confirmPassword').value.trim();
        const className = document.getElementById('registerClassName').value.trim();
        const agreement = document.getElementById('agreement').checked;
    
        // 表单验证
        if (!studentId) {
            showError('registerStudentId', '请输入学号');
            return;
        }
    
        if (!/^[0-9]{7,10}$/.test(studentId)) {
            showError('registerStudentId', '学号格式不正确');
            return;
        }
    
        if (!name) {
            showError('registerName', '请输入姓名');
            return;
        }
    
        if (name.length < 2 || name.length > 10) {
            showError('registerName', '姓名长度必须在2-10个字符之间');
            return;
        }
    
        if (!password) {
            showError('registerPassword', '请输入密码');
            return;
        }
    
        if (password.length < 6 || password.length > 20) {
            showError('registerPassword', '密码长度必须在6-20个字符之间');
            return;
        }
    
        if (password !== confirmPassword) {
            showError('confirmPassword', '两次输入的密码不一致');
            return;
        }
    
        if (!agreement) {
            alert('请阅读并同意服务条款和隐私政策');
            return;
        }
    
        // 显示加载状态
        const submitBtn = registerForm.querySelector('.submit-btn');
        const originalText = submitBtn.textContent;
        submitBtn.textContent = '注册中...';
        submitBtn.disabled = true;
    
        try {
            // 构建注册数据
            const registerData = {
                studentId: studentId,
                name: name,
                password: password
            };
    
            // 添加可选字段
            if (className) registerData.className = className;
    
            // 发送注册请求
            const response = await fetch(`${API_BASE_URL}/register`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(registerData)
            });
    
            const result = await response.json();
    
            if (response.ok && result.code === 1) {
                // 注册成功
                showSuccess('注册成功！请登录');
    
                // 注册成功后切换到登录表单
                setTimeout(() => {
                    tabs[0].click();
                    // 清空注册表单
                    registerForm.reset();
                    // 预填登录表单
                    document.getElementById('loginIdentifier').value = studentId;
                }, 1500);
    
            } else {
                // 注册失败
                showError('registerStudentId', result.msg || '注册失败，请稍后重试');
            }
    
        } catch (error) {
            console.error('注册请求失败:', error);
            showError('registerStudentId', '网络错误，请稍后重试');
        } finally {
            // 恢复按钮状态
            submitBtn.textContent = originalText;
            submitBtn.disabled = false;
        }
    });

    // 显示错误信息
    function showError(inputId, message) {
        const inputElement = document.getElementById(inputId);
        let errorElement = inputElement.nextElementSibling;

        // 如果下一个元素不是错误消息元素，创建一个
        if (!errorElement || !errorElement.classList.contains('error-message')) {
            errorElement = document.createElement('div');
            errorElement.className = 'error-message';
            inputElement.parentNode.insertBefore(errorElement, inputElement.nextSibling);
        }

        errorElement.textContent = message;
        errorElement.style.display = 'block';
        errorElement.style.color = '#e74c3c';
        errorElement.style.fontSize = '12px';
        errorElement.style.marginTop = '5px';
        errorElement.style.animation = 'shake 0.5s cubic-bezier(.36,.07,.19,.97) both';

        // 输入框获得焦点时隐藏错误信息
        inputElement.addEventListener('focus', function() {
            errorElement.style.display = 'none';
        }, { once: true });

        // 输入框添加错误样式
        inputElement.style.borderColor = '#e74c3c';
        inputElement.addEventListener('input', function() {
            inputElement.style.borderColor = '';
            errorElement.style.display = 'none';
        }, { once: true });
    }

    // 显示成功信息
    function showSuccess(message) {
        // 创建成功提示元素
        const successDiv = document.createElement('div');
        successDiv.className = 'success-message';
        successDiv.textContent = message;
        successDiv.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background-color: #27ae60;
            color: white;
            padding: 15px 20px;
            border-radius: 8px;
            z-index: 1000;
            box-shadow: 0 4px 20px rgba(0,0,0,0.15);
            font-weight: 500;
            animation: slideInRight 0.3s ease-out;
        `;

        document.body.appendChild(successDiv);

        // 3秒后自动移除
        setTimeout(() => {
            if (successDiv.parentNode) {
                successDiv.style.animation = 'slideOutRight 0.3s ease-in';
                setTimeout(() => {
                    if (successDiv.parentNode) {
                        successDiv.parentNode.removeChild(successDiv);
                    }
                }, 300);
            }
        }, 3000);
    }

    // 页面加载时检查是否有保存的用户信息
    function checkSavedUserInfo() {
        const savedUserInfo = localStorage.getItem('userInfo');
        if (savedUserInfo) {
            try {
                const userInfo = JSON.parse(savedUserInfo);
                if (userInfo.rememberMe && userInfo.identifier) {
                    document.getElementById('loginIdentifier').value = userInfo.identifier;
                    document.getElementById('rememberMe').checked = true;
                    if (userInfo.userType) {
                        document.getElementById('userType').value = userInfo.userType;
                    }
                }
            } catch (e) {
                console.error('解析保存的用户信息失败:', e);
            }
        }
    }

    // 检查是否已经登录（仅在需要时调用，不在登录页面自动调用）
    function checkLoginStatus() {
        const token = localStorage.getItem('token');
        if (token) {
            // 已登录，跳转到仪表板
            window.location.href = 'dashboard.html';
        }
    }

    // 初始化 - 移除自动登录检查
    // checkLoginStatus(); // 注释掉这行
    checkSavedUserInfo();
});