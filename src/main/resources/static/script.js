document.addEventListener('DOMContentLoaded', function() {
    // API基础URL
    const API_BASE_URL = '/gcs';
    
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
        const studentId = document.getElementById('loginUsername').value.trim();
        const password = document.getElementById('loginPassword').value.trim();
        const rememberMe = document.getElementById('rememberMe').checked;
        
        // 表单验证
        if (!studentId) {
            showError('loginUsername', '请输入学号');
            return;
        }
        
        if (!password) {
            showError('loginPassword', '请输入密码');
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
                    studentId: studentId,
                    password: password
                })
            });
            
            const result = await response.json();
            
            if (response.ok && result.success) {
                // 登录成功
                showSuccess('登录成功！');
                
                // 如果选择记住我，保存用户信息到localStorage
                if (rememberMe) {
                    localStorage.setItem('userInfo', JSON.stringify({
                        studentId: studentId,
                        rememberMe: true
                    }));
                }
                
                // 保存token（如果后端返回）
                if (result.data && result.data.token) {
                    localStorage.setItem('token', result.data.token);
                }
                
                // 跳转到主页面或仪表板
                setTimeout(() => {
                    window.location.href = '/dashboard.html'; // 或者您的主页面URL
                }, 1500);
                
            } else {
                // 登录失败
                showError('loginPassword', result.message || '登录失败，请检查学号和密码');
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
    const registerForm = document.getElementById('registerForm');
    registerForm.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        // 获取表单数据
        const studentId = document.getElementById('registerUsername').value.trim();
        const className = document.getElementById('registerClass').value.trim();
        const userName = document.getElementById('registerName').value.trim();
        const password = document.getElementById('registerPassword').value.trim();
        const confirmPassword = document.getElementById('confirmPassword').value.trim();
        const agreement = document.getElementById('agreement').checked;
        
        // 表单验证
        if (!studentId) {
            showError('registerUsername', '请输入学号');
            return;
        }
        
        if (!className) {
            showError('registerClass', '请输入班级');
            return;
        }
        
        if (!userName) {
            showError('registerName', '请输入姓名');
            return;
        }
        
        if (!password) {
            showError('registerPassword', '请输入密码');
            return;
        } else if (password.length < 6) {
            showError('registerPassword', '密码长度至少为6个字符');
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
            // 发送注册请求
            const response = await fetch(`${API_BASE_URL}/register`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    studentId: studentId,
                    password: password,
                    userName: userName,
                    className: className,
                    status: 1 // 默认状态为1（正常）
                })
            });
            
            const result = await response.json();
            
            if (response.ok && result.success) {
                // 注册成功
                showSuccess('注册成功！请登录');
                
                // 注册成功后切换到登录表单
                setTimeout(() => {
                    tabs[0].click();
                    // 清空注册表单
                    registerForm.reset();
                }, 1500);
                
            } else {
                // 注册失败
                showError('registerUsername', result.message || '注册失败，请稍后重试');
            }
            
        } catch (error) {
            console.error('注册请求失败:', error);
            showError('registerUsername', '网络错误，请稍后重试');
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
        
        // 输入框获得焦点时隐藏错误信息
        inputElement.addEventListener('focus', function() {
            errorElement.style.display = 'none';
        });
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
            border-radius: 5px;
            z-index: 1000;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        `;
        
        document.body.appendChild(successDiv);
        
        // 3秒后自动移除
        setTimeout(() => {
            if (successDiv.parentNode) {
                successDiv.parentNode.removeChild(successDiv);
            }
        }, 3000);
    }
    
    // 页面加载时检查是否有保存的用户信息
    function checkSavedUserInfo() {
        const savedUserInfo = localStorage.getItem('userInfo');
        if (savedUserInfo) {
            const userInfo = JSON.parse(savedUserInfo);
            if (userInfo.rememberMe && userInfo.studentId) {
                document.getElementById('loginUsername').value = userInfo.studentId;
                document.getElementById('rememberMe').checked = true;
            }
        }
    }
    
    // 初始化时检查保存的用户信息
    checkSavedUserInfo();
});