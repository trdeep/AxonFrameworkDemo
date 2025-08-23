package cn.treedeep.king.admin.repository;

import cn.treedeep.king.admin.entity.AccountSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}