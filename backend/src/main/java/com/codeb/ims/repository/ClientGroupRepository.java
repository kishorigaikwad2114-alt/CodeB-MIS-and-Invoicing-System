package com.codeb.ims.repository;

import com.codeb.ims.model.ClientGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientGroupRepository extends JpaRepository<ClientGroup, Long> {
    boolean existsByGroupNameIgnoreCase(String groupName);

    boolean existsByGroupNameIgnoreCaseAndGroupIdNot(String groupName, Long groupId);

    @Query(value = "SELECT COUNT(*) FROM chains WHERE group_id = :groupId", nativeQuery = true)
    long countChainsByGroupId(@Param("groupId") Long groupId);
}
