package cn.treedeep.king.admin.module.account.infrastructure.repository;

import cn.treedeep.king.admin.module.account.infrastructure.entity.TransactionEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 交易记录 Repository
 */
@Repository
public interface TransactionEntryRepository extends JpaRepository<TransactionEntry, String> {
    
    /**
     * 根据账户ID查找所有交易记录，按时间倒序排列
     * 
     * @param accountId 账户ID
     * @return 交易记录列表
     */
    List<TransactionEntry> findByAccountIdOrderByTimestampDesc(String accountId);

    /**
     * 分页查询指定账户的交易记录
     * 
     * @param accountId 账户ID
     * @param pageable 分页参数
     * @return 分页交易记录
     */
    Page<TransactionEntry> findByAccountId(String accountId, Pageable pageable);
}