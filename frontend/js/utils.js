/**
 * 中国悦航系统 - 通用工具函数
 */

// API基础URL
const API_BASE = 'http://localhost:8080/api';

/**
 * 获取当前登录用户信息
 */
function getCurrentUser() {
    const userStr = localStorage.getItem('currentUser');
    if (userStr) {
        try {
            return JSON.parse(userStr);
        } catch (e) {
            console.error('解析用户信息失败', e);
            return null;
        }
    }
    return null;
}

/**
 * 保存用户信息到本地
 */
function saveUserInfo(user) {
    localStorage.setItem('currentUser', JSON.stringify(user));
}

/**
 * 清除用户信息
 */
function clearUserInfo() {
    localStorage.removeItem('currentUser');
}

/**
 * 检查是否已登录
 */
function isLoggedIn() {
    return getCurrentUser() !== null;
}

/**
 * 检查是否为管理员
 */
function isAdmin() {
    const user = getCurrentUser();
    return user && user.role === 'admin';
}

/**
 * 路由守卫 - 需要登录的页面
 */
function requireAuth() {
    if (!isLoggedIn()) {
        // 未登录，跳转到登录页
        window.location.href = 'login.html?redirect=' + encodeURIComponent(window.location.href);
        return false;
    }
    return true;
}

/**
 * 路由守卫 - 需要管理员权限的页面
 */
function requireAdmin() {
    if (!isLoggedIn()) {
        // 未登录，跳转到登录页
        window.location.href = 'login.html?redirect=' + encodeURIComponent(window.location.href);
        return false;
    }
    
    if (!isAdmin()) {
        // 不是管理员，跳转到首页
        alert('您没有权限访问此页面');
        window.location.href = 'index.html';
        return false;
    }
    return true;
}

/**
 * 操作前检查登录（用于预订等操作）
 */
function requireAuthForAction(message) {
    if (!isLoggedIn()) {
        if (message) {
            alert(message);
        } else {
            alert('请先登录后再进行操作');
        }
        window.location.href = 'login.html?redirect=' + encodeURIComponent(window.location.href);
        return false;
    }
    return true;
}

/**
 * 显示错误信息
 */
function showError(elementId, message) {
    const element = document.getElementById(elementId);
    if (element) {
        element.textContent = message;
        element.classList.remove('hidden');
        setTimeout(() => element.classList.add('hidden'), 5000);
    }
}

/**
 * 隐藏错误信息
 */
function hideError(elementId) {
    const element = document.getElementById(elementId);
    if (element) {
        element.classList.add('hidden');
    }
}

/**
 * 关闭模态框
 */
function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'none';
    }
}

/**
 * 格式化日期
 */
function formatDate(date) {
    if (!date) return '';
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hours = String(d.getHours()).padStart(2, '0');
    const minutes = String(d.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

/**
 * 格式化金额
 */
function formatMoney(amount) {
    if (!amount) return '¥0';
    return '¥' + parseFloat(amount).toFixed(2);
}

/**
 * 获取订单状态文本
 */
function getOrderStatusText(status) {
    const statusMap = {
        0: '待支付',
        1: '已支付',
        2: '已出票',
        3: '已取消',
        4: '已退款'
    };
    return statusMap[status] || '未知';
}

/**
 * 获取订单状态样式类
 */
function getOrderStatusClass(status) {
    const classMap = {
        0: 'badge-warning',
        1: 'badge-success',
        2: 'badge-info',
        3: 'badge-danger',
        4: 'badge-secondary'
    };
    return classMap[status] || 'badge-secondary';
}

/**
 * 获取舱位等级文本
 */
function getSeatClassText(seatClass) {
    const classMap = {
        'ECONOMY': '经济舱',
        'BUSINESS': '商务舱',
        'FIRST': '头等舱'
    };
    return classMap[seatClass] || seatClass;
}

/**
 * 获取舱位等级样式类
 */
function getSeatClassClass(seatClass) {
    const classMap = {
        'ECONOMY': 'seat-economy',
        'BUSINESS': 'seat-business',
        'FIRST': 'seat-first'
    };
    return classMap[seatClass] || '';
}

/**
 * 确认对话框
 */
function confirmAction(message) {
    return confirm(message);
}

/**
 * 提示对话框
 */
function showAlert(message, callback) {
    alert(message);
    if (callback && typeof callback === 'function') {
        callback();
    }
}

/**
 * 页面加载完成后的通用初始化
 */
function initPage() {
    // 设置日期选择器的限制
    setDateConstraints();
}

/**
 * 设置日期选择器的限制（今天及之后一个月内）
 */
function setDateConstraints() {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const minDate = today.toISOString().split('T')[0];
    
    const maxDate = new Date();
    maxDate.setMonth(maxDate.getMonth() + 1);
    const maxDateStr = maxDate.toISOString().split('T')[0];
    
    const dateInputs = document.querySelectorAll('input[type="date"]');
    dateInputs.forEach(input => {
        input.setAttribute('min', minDate);
        input.setAttribute('max', maxDateStr);
    });
}

/**
 * 加载省份列表
 */
async function loadProvinces(selectId) {
    try {
        console.log('开始加载省份列表...');
        console.log('请求URL:', `${API_BASE}/flight/flight/locations`);
        
        const response = await fetch(`${API_BASE}/flight/flight/locations`);
        console.log('响应状态:', response.status);
        
        if (!response.ok) {
            console.error('请求失败，状态码:', response.status);
            throw new Error(`HTTP错误：${response.status}`);
        }
        
        const data = await response.json();
        console.log('响应数据:', data);
        
        if (data.code === 200) {
            const select = document.getElementById(selectId);
            if (!select) {
                console.error('找不到元素:', selectId);
                return;
            }
            
            console.log('省份数量:', data.data.length);
            data.data.forEach(province => {
                select.innerHTML += `<option value="${province.provinceName}">${province.provinceName}</option>`;
            });
            console.log('省份加载完成');
        } else {
            console.error('API返回错误:', data.message);
            throw new Error(data.message || '加载失败');
        }
    } catch (error) {
        console.error('加载省份失败:', error);
        console.error('错误详情:', error.message);
        // 不弹出alert，只在控制台显示，避免影响用户体验
    }
}

/**
 * 根据省份加载城市列表
 */
async function loadCitiesByProvince(provinceSelectId, citySelectId) {
    const province = document.getElementById(provinceSelectId).value;
    const citySelect = document.getElementById(citySelectId);
    
    // 清空城市选择
    citySelect.innerHTML = '<option value="">请选择</option>';
    
    if (!province) {
        return;
    }
    
    try {
        console.log('加载城市列表，省份:', province);
        const response = await fetch(`${API_BASE}/flight/flight/cities/${province}`);
        console.log('响应状态:', response.status);
        
        if (!response.ok) {
            console.error('请求失败，状态码:', response.status);
            return;
        }
        
        const data = await response.json();
        console.log('城市数据:', data);
        
        if (data.code === 200) {
            data.data.forEach(city => {
                citySelect.innerHTML += `<option value="${city.cityName}">${city.cityName}</option>`;
            });
            console.log('城市加载完成');
        }
    } catch (error) {
        console.error('加载城市失败', error);
    }
}

/**
 * 加载城市列表（旧版，保留以兼容）
 */
async function loadCities(selectId) {
    try {
        const response = await fetch(`${API_BASE}/flight/flight/cities`);
        const data = await response.json();
        
        if (data.code === 200) {
            const select = document.getElementById(selectId);
            if (!select) return;
            
            data.data.forEach(city => {
                select.innerHTML += `<option value="${city}">${city}</option>`;
            });
        }
    } catch (error) {
        console.error('加载城市失败', error);
    }
}

/**
 * 加载航空公司列表
 */
async function loadAirlines(selectId) {
    try {
        const response = await fetch(`${API_BASE}/flight/flight/airlines`);
        const data = await response.json();
        
        if (data.code === 200) {
            const select = document.getElementById(selectId);
            if (!select) return;
            
            data.data.forEach(airline => {
                select.innerHTML += `<option value="${airline}">${airline}</option>`;
            });
        }
    } catch (error) {
        console.error('加载航空公司失败', error);
    }
}

/**
 * 更新导航栏状态（根据登录状态和用户角色）
 */
function updateNavStatus() {
    const user = getCurrentUser();
    
    // 获取导航栏元素（使用安全检查）
    const btnLogin = document.getElementById('btnLogin');
    const btnLogout = document.getElementById('btnLogout');
    const btnFlightManage = document.getElementById('btnFlightManage');
    const btnPriceManage = document.getElementById('btnPriceManage');
    const btnOrders = document.getElementById('btnOrders');
    
    if (user) {
        // 已登录
        if (btnLogin) btnLogin.classList.add('hidden');
        if (btnLogout) btnLogout.classList.remove('hidden');
        
        // 根据角色显示不同的导航按钮
        if (user.role === 'admin') {
            // 管理员显示航班管理、价格管理
            if (btnFlightManage) btnFlightManage.classList.remove('hidden');
            if (btnPriceManage) btnPriceManage.classList.remove('hidden');
            if (btnOrders) btnOrders.textContent = '订单管理';
        } else {
            // 普通用户隐藏管理功能
            if (btnFlightManage) btnFlightManage.classList.add('hidden');
            if (btnPriceManage) btnPriceManage.classList.add('hidden');
            if (btnOrders) btnOrders.textContent = '我的订单';
        }
    } else {
        // 未登录
        if (btnLogin) btnLogin.classList.remove('hidden');
        if (btnLogout) btnLogout.classList.add('hidden');
        if (btnFlightManage) btnFlightManage.classList.add('hidden');
        if (btnPriceManage) btnPriceManage.classList.add('hidden');
        if (btnOrders) btnOrders.textContent = '我的订单';
    }
}

/**
 * 登出
 */
async function logout() {
    try {
        await fetch(`${API_BASE}/order/user/logout`, { method: 'POST' });
    } catch (error) {
        console.error('登出请求失败', error);
    }
    
    clearUserInfo();
    window.location.href = 'login.html';
}
