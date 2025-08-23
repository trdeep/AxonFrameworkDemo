// KingAdmin Axon 表格式界面 JavaScript 代码
// 实现表格数据展示和模态框操作

class AccountManagerApp {
    constructor() {
        this.baseURL = '/api/accounts';
        // 分页相关属性
        this.currentPage = 0;
        this.pageSize = 10;
        this.totalPages = 0;
        this.totalElements = 0;
        this.currentSort = 'createdAt';
        this.currentDirection = 'desc';
        this.init();
    }

    init() {
        this.bindEvents();
        this.loadAccountsData(); // 页面加载时自动加载数据
    }

    // 绑定事件监听器
    bindEvents() {
        // 工具栏按钮
        document.getElementById('refreshAccountsBtn').addEventListener('click', () => this.loadAccountsData());
        document.getElementById('createAccountModalBtn').addEventListener('click', () => this.openCreateAccountModal());
        document.getElementById('createFirstAccountBtn').addEventListener('click', () => this.openCreateAccountModal());
        document.getElementById('searchBtn').addEventListener('click', () => this.searchAccounts());
        
        // 搜索框回车键
        document.getElementById('searchInput').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.searchAccounts();
            }
        });

        // 分页控件
        document.getElementById('pageSize').addEventListener('change', () => this.loadAccountsData());
        document.getElementById('sortField').addEventListener('change', () => this.loadAccountsData());
        document.getElementById('sortDirection').addEventListener('change', () => this.loadAccountsData());

        // 分页导航
        document.getElementById('firstPageBtn').addEventListener('click', () => this.goToPage(0));
        document.getElementById('prevPageBtn').addEventListener('click', () => this.goToPage(this.currentPage - 1));
        document.getElementById('nextPageBtn').addEventListener('click', () => this.goToPage(this.currentPage + 1));
        document.getElementById('lastPageBtn').addEventListener('click', () => this.goToPage(this.totalPages - 1));

        // 表单提交
        document.getElementById('createAccountForm').addEventListener('submit', (e) => this.createAccount(e));
        document.getElementById('depositForm').addEventListener('submit', (e) => this.deposit(e));
        document.getElementById('withdrawForm').addEventListener('submit', (e) => this.withdraw(e));

        // 日志清空
        document.getElementById('clearLogBtn').addEventListener('click', () => this.clearLog());

        // 模态框遮罩点击关闭
        document.getElementById('modalOverlay').addEventListener('click', () => this.closeAllModals());
    }

    // 显示加载状态
    showLoading() {
        document.getElementById('loadingOverlay').style.display = 'flex';
    }

    // 隐藏加载状态
    hideLoading() {
        document.getElementById('loadingOverlay').style.display = 'none';
    }

    // 添加操作日志
    addLog(message, type = 'info') {
        // 显示 Toast 消息提示
        this.showToast(message, type);
        
        // 记录操作日志
        const logContainer = document.getElementById('operationLog');
        const logElement = document.createElement('div');
        logElement.className = `log-item log-${type}`;
        logElement.innerHTML = `
            <span class="log-time">[${new Date().toLocaleString()}]</span>
            <span class="log-message">${message}</span>
        `;
        
        // 添加到日志列表顶部
        logContainer.insertBefore(logElement, logContainer.firstChild);

        // 限制日志数量，最多保留50条
        const logItems = logContainer.querySelectorAll('.log-item');
        if (logItems.length > 50) {
            for (let i = 50; i < logItems.length; i++) {
                logItems[i].remove();
            }
        }

        // 添加动画效果
        logElement.style.opacity = '0';
        logElement.style.transform = 'translateX(-20px)';
        setTimeout(() => {
            logElement.style.transition = 'all 0.3s ease';
            logElement.style.opacity = '1';
            logElement.style.transform = 'translateX(0)';
        }, 50);
    }

    // 显示 Toast 消息
    showToast(message, type = 'info') {
        // 创建 Toast 容器（如果不存在）
        let toastContainer = document.getElementById('toastContainer');
        if (!toastContainer) {
            toastContainer = document.createElement('div');
            toastContainer.id = 'toastContainer';
            toastContainer.className = 'toast-container';
            document.body.appendChild(toastContainer);
        }

        // 创建 Toast 元素
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        
        // 添加图标
        let icon = '';
        switch (type) {
            case 'success':
                icon = '✓';
                break;
            case 'error':
                icon = '✗';
                break;
            case 'warning':
                icon = '⚠';
                break;
            default:
                icon = 'ℹ';
        }

        toast.innerHTML = `
            <div class="toast-icon">${icon}</div>
            <div class="toast-message">${message}</div>
            <div class="toast-close" onclick="this.parentElement.remove()">×</div>
        `;

        // 添加到容器
        toastContainer.appendChild(toast);

        // 显示动画
        setTimeout(() => {
            toast.classList.add('toast-show');
        }, 100);

        // 自动移除
        setTimeout(() => {
            toast.classList.add('toast-hide');
            setTimeout(() => {
                if (toast.parentElement) {
                    toast.remove();
                }
            }, 300);
        }, 4000);
    }

    // 清空操作日志
    clearLog() {
        const logContainer = document.getElementById('operationLog');
        logContainer.innerHTML = '';
        this.addLog('操作日志已清空', 'info');
    }

    // 异步请求封装
    async request(url, options = {}) {
        try {
            this.showLoading();
            const response = await fetch(url, {
                headers: {
                    'Content-Type': 'application/json',
                    ...options.headers
                },
                ...options
            });

            let result;
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                result = await response.json();
            } else {
                result = await response.text();
            }

            this.hideLoading();

            if (response.ok) {
                return { success: true, data: result, status: response.status };
            } else {
                return { success: false, error: result, status: response.status };
            }
        } catch (error) {
            this.hideLoading();
            return { success: false, error: error.message };
        }
    }

    // 加载账户数据（临时使用非分页API）
    async loadAccountsData(page = 0) {
        // 获取分页参数
        this.pageSize = parseInt(document.getElementById('pageSize').value);
        this.currentSort = document.getElementById('sortField').value;
        this.currentDirection = document.getElementById('sortDirection').value;
        this.currentPage = page;

        // 临时使用非分页API
        const result = await this.request(this.baseURL);
        
        if (result.success) {
            const accounts = result.data;
            
            // 手动分页处理
            const startIndex = this.currentPage * this.pageSize;
            const endIndex = startIndex + this.pageSize;
            const pageContent = accounts.slice(startIndex, endIndex);
            
            // 手动排序
            pageContent.sort((a, b) => {
                let aVal = a[this.currentSort];
                let bVal = b[this.currentSort];
                
                if (this.currentDirection === 'desc') {
                    return bVal > aVal ? 1 : -1;
                } else {
                    return aVal > bVal ? 1 : -1;
                }
            });
            
            // 构造分页数据
            const pageData = {
                content: pageContent,
                page: this.currentPage,
                size: this.pageSize,
                totalElements: accounts.length,
                totalPages: Math.ceil(accounts.length / this.pageSize),
                first: this.currentPage === 0,
                last: this.currentPage >= Math.ceil(accounts.length / this.pageSize) - 1
            };
            
            this.totalPages = pageData.totalPages;
            this.totalElements = pageData.totalElements;
            
            this.renderAccountsTable(pageData.content);
            this.updatePagination(pageData);
            
            if (page === 0) {
                this.addLog(`成功加载 ${pageData.totalElements} 个账户`, 'success');
            }
        } else {
            this.addLog(`加载账户数据失败: ${result.error}`, 'error');
            this.renderAccountsTable([]);
        }
    }

    // 渲染账户表格
    renderAccountsTable(accounts) {
        const tableBody = document.getElementById('accountsTableBody');
        const noDataMessage = document.getElementById('noDataMessage');
        const table = document.getElementById('accountsTable');

        if (accounts.length === 0) {
            table.style.display = 'none';
            noDataMessage.style.display = 'block';
            return;
        }

        table.style.display = 'table';
        noDataMessage.style.display = 'none';

        tableBody.innerHTML = '';

        accounts.forEach(account => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td class="account-id" title="${account.accountId}">${account.accountId.substring(0, 8)}...</td>
                <td><strong>${account.accountNumber}</strong></td>
                <td>${account.holderName}</td>
                <td class="balance">¥${parseFloat(account.balance).toLocaleString('zh-CN', {minimumFractionDigits: 2})}</td>
                <td><span class="status-badge status-${account.status.toLowerCase()}">${this.getStatusText(account.status)}</span></td>
                <td>${new Date(account.createdAt).toLocaleString('zh-CN')}</td>
                <td class="actions">
                    <div class="action-buttons">
                        <button class="btn btn-sm btn-primary" onclick="app.openDepositModal('${account.accountId}', '${account.accountNumber}')" title="存款">
                            💰
                        </button>
                        <button class="btn btn-sm btn-warning" onclick="app.openWithdrawModal('${account.accountId}', '${account.accountNumber}', ${account.balance})" title="取款">
                            💸
                        </button>
                        <button class="btn btn-sm btn-info" onclick="app.openTransactionModal('${account.accountId}', '${account.accountNumber}')" title="交易历史">
                            📊
                        </button>
                        <button class="btn btn-sm ${account.status === 'ACTIVE' ? 'btn-danger' : 'btn-success'}" 
                                onclick="app.toggleAccountStatus('${account.accountId}', '${account.status}')" 
                                title="${account.status === 'ACTIVE' ? '冻结账户' : '激活账户'}">
                            ${account.status === 'ACTIVE' ? '❄️' : '🔓'}
                        </button>
                    </div>
                </td>
            `;
            tableBody.appendChild(row);
        });
    }

    // 获取状态文本
    getStatusText(status) {
        switch (status) {
            case 'ACTIVE':
                return '正常';
            case 'FROZEN':
                return '冻结';
            default:
                return status;
        }
    }

    // 更新分页信息
    updatePagination(pageData) {
        const pageInfo = document.getElementById('pageInfo');
        const pageNumbers = document.getElementById('pageNumbers');
        const firstPageBtn = document.getElementById('firstPageBtn');
        const prevPageBtn = document.getElementById('prevPageBtn');
        const nextPageBtn = document.getElementById('nextPageBtn');
        const lastPageBtn = document.getElementById('lastPageBtn');

        // 显示分页信息
        pageInfo.textContent = `第 ${pageData.page + 1} 页 / 共 ${pageData.totalPages} 页，总计 ${pageData.totalElements} 条记录`;

        // 生成页码按钮
        pageNumbers.innerHTML = '';
        if (pageData.totalPages > 0) {
            const startPage = Math.max(0, pageData.page - 2);
            const endPage = Math.min(pageData.totalPages - 1, pageData.page + 2);

            for (let i = startPage; i <= endPage; i++) {
                const pageBtn = document.createElement('span');
                pageBtn.className = `page-number ${i === pageData.page ? 'active' : ''}`;
                pageBtn.textContent = i + 1;
                pageBtn.onclick = () => this.goToPage(i);
                pageNumbers.appendChild(pageBtn);
            }
        }

        // 设置按钮状态
        firstPageBtn.disabled = pageData.first;
        prevPageBtn.disabled = pageData.first;
        nextPageBtn.disabled = pageData.last;
        lastPageBtn.disabled = pageData.last;
    }

    // 跳转到指定页
    goToPage(page) {
        if (page >= 0 && page < this.totalPages) {
            this.loadAccountsData(page);
        }
    }

    // 搜索账户
    async searchAccounts() {
        const searchText = document.getElementById('searchInput').value.trim();
        if (!searchText) {
            this.loadAccountsData(); // 如果搜索框为空，加载所有数据
            return;
        }

        // 先尝试按ID查询
        const result = await this.request(`${this.baseURL}/${searchText}`);
        
        if (result.success) {
            this.renderAccountsTable([result.data]);
            this.updatePagination({ page: 0, totalPages: 1, totalElements: 1, first: true, last: true });
            this.addLog(`找到匹配账户: ${result.data.accountNumber}`, 'success');
        } else {
            // 如果按ID查询失败，尝试从当前数据中查找
            this.addLog(`未找到账户: ${searchText}`, 'warning');
            this.renderAccountsTable([]);
        }
    }

    // ===== 模态框操作 =====

    // 打开创建账户模态框
    openCreateAccountModal() {
        this.showModal('createAccountModal');
        document.getElementById('createAccountForm').reset();
    }

    // 打开存款模态框
    openDepositModal(accountId, accountNumber) {
        this.showModal('depositModal');
        document.getElementById('depositAccountId').value = accountId;
        document.getElementById('depositAccountNumber').value = accountNumber;
        document.getElementById('depositAmount').value = '';
        document.getElementById('depositAmount').focus();
    }

    // 打开取款模态框
    openWithdrawModal(accountId, accountNumber, balance) {
        this.showModal('withdrawModal');
        document.getElementById('withdrawAccountId').value = accountId;
        document.getElementById('withdrawAccountNumber').value = accountNumber;
        document.getElementById('withdrawCurrentBalance').value = `¥${parseFloat(balance).toLocaleString('zh-CN', {minimumFractionDigits: 2})}`;
        document.getElementById('withdrawAmount').value = '';
        document.getElementById('withdrawAmount').max = balance;
        document.getElementById('withdrawAmount').focus();
    }

    // 打开交易历史模态框
    async openTransactionModal(accountId, accountNumber) {
        this.showModal('transactionModal');
        document.getElementById('transactionAccountId').textContent = accountId;
        document.getElementById('transactionAccountNumber').textContent = accountNumber;
        
        // 加载交易历史
        await this.loadTransactionHistory(accountId);
    }

    // 加载交易历史
    async loadTransactionHistory(accountId) {
        const result = await this.request(`${this.baseURL}/${accountId}/transactions`);
        
        if (result.success) {
            this.renderTransactionTable(result.data);
        } else {
            this.addLog(`加载交易历史失败: ${result.error}`, 'error');
            this.renderTransactionTable([]);
        }
    }

    // 渲染交易历史表格
    renderTransactionTable(transactions) {
        const tableBody = document.getElementById('transactionTableBody');
        const noDataMessage = document.getElementById('noTransactionMessage');
        const table = tableBody.closest('table');

        if (transactions.length === 0) {
            table.style.display = 'none';
            noDataMessage.style.display = 'block';
            return;
        }

        table.style.display = 'table';
        noDataMessage.style.display = 'none';

        tableBody.innerHTML = '';

        transactions.forEach(transaction => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${new Date(transaction.timestamp).toLocaleString('zh-CN')}</td>
                <td><span class="transaction-type transaction-${transaction.transactionType.toLowerCase()}">${this.getTransactionTypeText(transaction.transactionType)}</span></td>
                <td class="amount">¥${parseFloat(transaction.amount).toLocaleString('zh-CN', {minimumFractionDigits: 2})}</td>
                <td class="balance">¥${parseFloat(transaction.balanceAfter).toLocaleString('zh-CN', {minimumFractionDigits: 2})}</td>
                <td>${transaction.description || '-'}</td>
            `;
            tableBody.appendChild(row);
        });
    }

    // 获取交易类型文本
    getTransactionTypeText(type) {
        switch (type) {
            case 'INITIAL_DEPOSIT':
                return '开户存款';
            case 'DEPOSIT':
                return '存款';
            case 'WITHDRAW':
                return '取款';
            default:
                return type;
        }
    }

    // 显示模态框
    showModal(modalId) {
        document.getElementById('modalOverlay').style.display = 'block';
        document.getElementById(modalId).style.display = 'block';
        document.body.style.overflow = 'hidden';
    }

    // 关闭模态框
    closeModal(modalId) {
        document.getElementById(modalId).style.display = 'none';
        document.getElementById('modalOverlay').style.display = 'none';
        document.body.style.overflow = 'auto';
    }

    // 关闭所有模态框
    closeAllModals() {
        const modals = document.querySelectorAll('.modal');
        modals.forEach(modal => {
            modal.style.display = 'none';
        });
        document.getElementById('modalOverlay').style.display = 'none';
        document.body.style.overflow = 'auto';
    }

    // ===== 业务操作 =====

    // 创建账户
    async createAccount(event) {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const accountData = {
            accountNumber: formData.get('accountNumber'),
            holderName: formData.get('holderName'),
            initialDeposit: parseFloat(formData.get('initialDeposit'))
        };

        const result = await this.request(this.baseURL, {
            method: 'POST',
            body: JSON.stringify(accountData)
        });

        if (result.success) {
            this.addLog(`账户创建成功: ${accountData.accountNumber}`, 'success');
            this.closeModal('createAccountModal');
            this.loadAccountsData(); // 重新加载数据
        } else {
            this.addLog(`创建账户失败: ${result.error}`, 'error');
        }
    }

    // 存款
    async deposit(event) {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const accountId = formData.get('accountId');
        const amount = parseFloat(formData.get('amount'));

        const result = await this.request(`${this.baseURL}/${accountId}/deposit`, {
            method: 'POST',
            body: JSON.stringify({ amount })
        });

        if (result.success) {
            this.addLog(`存款成功: ¥${amount}`, 'success');
            this.closeModal('depositModal');
            this.loadAccountsData(); // 重新加载数据
        } else {
            this.addLog(`存款失败: ${result.error}`, 'error');
        }
    }

    // 取款
    async withdraw(event) {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const accountId = formData.get('accountId');
        const amount = parseFloat(formData.get('amount'));

        const result = await this.request(`${this.baseURL}/${accountId}/withdraw`, {
            method: 'POST',
            body: JSON.stringify({ amount })
        });

        if (result.success) {
            this.addLog(`取款成功: ¥${amount}`, 'success');
            this.closeModal('withdrawModal');
            this.loadAccountsData(); // 重新加载数据
        } else {
            this.addLog(`取款失败: ${result.error}`, 'error');
        }
    }

    // 切换账户状态
    async toggleAccountStatus(accountId, currentStatus) {
        const action = currentStatus === 'ACTIVE' ? 'freeze' : 'activate';
        const actionText = currentStatus === 'ACTIVE' ? '冻结' : '激活';
        
        if (!confirm(`确定要${actionText}该账户吗？`)) {
            return;
        }

        const result = await this.request(`${this.baseURL}/${accountId}/${action}`, {
            method: 'POST'
        });

        if (result.success) {
            this.addLog(`账户${actionText}成功`, 'success');
            this.loadAccountsData(); // 重新加载数据
        } else {
            this.addLog(`账户${actionText}失败: ${result.error}`, 'error');
        }
    }
}

// 全局变量，用于模态框操作
let app;

// 全局函数，用于HTML中的onclick事件
function closeModal(modalId) {
    app.closeModal(modalId);
}

// 页面加载完成后初始化应用
document.addEventListener('DOMContentLoaded', () => {
    app = new AccountManagerApp();
});