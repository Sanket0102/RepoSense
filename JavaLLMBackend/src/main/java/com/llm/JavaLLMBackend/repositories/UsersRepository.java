package com.llm.JavaLLMBackend.repositories;

import com.llm.JavaLLMBackend.entity.UserEntity;
import com.llm.JavaLLMBackend.entity.UserQuestionSummary;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsersRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByGithubId(Long githubId);

    Optional<UserEntity> findByUuid(UUID uuid);

    @Query(value = "select u.github_username as githubUsername, r.name ,cm.content,r.chunk_count as chunkCount ,cm.created_at as createdAt\n" +
            "from users u inner join repository r \n" +
            "on u.uuid = r.user_id\n" +
            "inner join chat_session cs \n" +
            "on cs.user_id = u.uuid\n" +
            "inner join chat_message cm\n" +
            "on cm.session_id = cs.id where cm.message_role = 'USER_ROLE'" +
            "and u.uuid = :userId", nativeQuery = true)
    List<UserQuestionSummary> getUserQuestion(@Param("userId") UUID uuid);

    @Query(value = "select u.email_ids from user_email_ids u where user_id =:user_id ",nativeQuery = true)
    List<String> findEmailIdsByGithubUsername(@Param("user_id") UUID userId);
}
