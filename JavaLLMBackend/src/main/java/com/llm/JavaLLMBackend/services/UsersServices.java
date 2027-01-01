package com.llm.JavaLLMBackend.services;

import com.llm.JavaLLMBackend.client.GithubClient;
import com.llm.JavaLLMBackend.dto.EmailBody;
import com.llm.JavaLLMBackend.entity.UserEntity;
import com.llm.JavaLLMBackend.repositories.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsersServices {

    private final UsersRepository usersRepository;
    private final TextEncryptor textEncryptor;
    private final RedisService redisService;
    private final GithubClient githubClient;

    @Transactional
    public UserEntity getUser(UUID uuid){
        Long startTime = System.currentTimeMillis();
        UserEntity userEntity = redisService.get("uuid_" + uuid.toString(),UserEntity.class);
        if(userEntity != null){
            System.out.println("Returned Data From the Redis in " + (System.currentTimeMillis() - startTime) + " ms");
            return userEntity;
        }
        else {
            return usersRepository.findByUuid(uuid)
                    .orElseThrow(() -> new RuntimeException("User Not Found"));

        }
    }

    public String decryptAccessToken(UserEntity user){
        return textEncryptor.decrypt(user.getAccessToken());
    }

    private static Long toLong(Object value){
        if(value instanceof Number number){
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    public UserEntity upsertFromGithub(Map<String, Object> attributes, String accessToken, String scopes) {
        Long githubId = toLong(attributes.get("id"));
        String login = String.valueOf(attributes.get("login"));
        String name = attributes.get("name") != null
                ? String.valueOf(attributes.get("name")) : login;
        String avatarUrl = attributes.get("avatar_url") != null ? String.valueOf(attributes.get("avatar_url")):null;
        String encryptedToken = textEncryptor.encrypt(accessToken);

        List<EmailBody> emailList = githubClient.fetchEmail(accessToken);

        List<String> emailsStringList = convertEmailBodyToEmails(emailList);

        UserEntity user = usersRepository.findByGithubId(githubId).orElseGet(UserEntity::new);
        user.setGithubId(githubId);
        user.setGithubUsername(name);
        user.setAvatarUrl(avatarUrl);
        user.setAccessToken(encryptedToken);
        user.setDisplayName(name);
        user.setTokenScopes(scopes);
        user.setEmailIds(emailsStringList);
        usersRepository.save(user);
        if(!redisService.hasKey("uuid_" + user.getUuid())){
            redisService.set("uuid_"+user.getUuid().toString(),user,300L);
        }
        return user;
    }

    public List<String> convertEmailBodyToEmails(List<EmailBody> emailBodies){
        List<String> emailIds = emailBodies.stream().map(
                emailBody -> {
                    if(emailBody.isVerified()){
                        return emailBody.getEmail();
                    }else {
                        return null;
                    }
                }
        ).toList();
        return emailIds;
    }

    public List<String> getEmailList(UUID userId){
        List<String> emails = usersRepository.findEmailIdsByGithubUsername(userId);
        return emails;
    }
}
