package com.iot.iotland.domain.mapper;

import com.iot.iotland.domain.dto.response.DomainWithUserDtoResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DomainWithUserMapper {
    /**
     * Find by domain id
     *
     * @param domainId
     * @return domain with user info
     */
    DomainWithUserDtoResponse findWithUserById(@Param("domainId") int domainId);

    /**
     * Find by user id
     *
     * @param userId
     * @return domain with user info
     */
    DomainWithUserDtoResponse findWithUserByUserId(@Param("userId") int userId);

    /**
     * Find all paged
     *
     * @param offset
     * @param size
     * @return list domain with user info
     */
    List<DomainWithUserDtoResponse> findDomainWithUserAllPaged(
            @Param("searchDomain") String searchDomain,
            @Param("searchUserName") String searchUserName,
            @Param("searchUserPhone") String searchUserPhone,
            @Param("searchUserEmail") String searchUserEmail,
            @Param("offset") int offset,
            @Param("size") int size);

    /**
     * Count with search filter
     *
     * @param searchDomain
     * @param searchUserName
     * @param searchUserPhone
     * @param searchUserEmail
     * @return số lượng domain
     */
    long countWithSearch(@Param("searchDomain") String searchDomain, @Param("searchUserName") String searchUserName, @Param("searchUserPhone") String searchUserPhone, @Param("searchUserEmail") String searchUserEmail);

    List<DomainWithUserDtoResponse> findDomainWithUserAllPagedByUsername(
            @Param("searchDomain") String searchDomain,
            @Param("searchUserName") String searchUserName,
            @Param("searchUserPhone") String searchUserPhone,
            @Param("searchUserEmail") String searchUserEmail,
            @Param("offset") int offset,
            @Param("size") int size);

    long countWithSearchByUsername(@Param("searchDomain") String searchDomain, @Param("searchUserName") String searchUserName, @Param("searchUserPhone") String searchUserPhone, @Param("searchUserEmail") String searchUserEmail);

}
