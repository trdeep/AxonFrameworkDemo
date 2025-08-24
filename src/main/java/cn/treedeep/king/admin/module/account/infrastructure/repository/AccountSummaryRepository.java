package cn.treedeep.king.admin.module.account.infrastructure.repository;

import cn.treedeep.king.admin.module.account.infrastructure.entity.AccountSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 账户摘要 Repository
 */
@Repository
public interface AccountSummaryRepository extends JpaRepository<AccountSummary, String> {
    
    /**
     * 根据账户号查找账户
     * 
     * @param accountNumber 账户号
     * @return 账户摘要
     */
    Optional<AccountSummary> findByAccountNumber(String accountNumber);
    
    /**
     * 根据用户ID查找账户列表
     * 
     * @param userId 用户ID
     * @return 账户摘要列表
     */
    List<AccountSummary> findByUserId(String userId);
    
    /**
     * 检查账户号是否已存在
     * 
     * @param accountNumber 账户号
     * @return 是否存在
     */
    boolean existsByAccountNumber(String accountNumber);
}