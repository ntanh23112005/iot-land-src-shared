package com.iot.iotland.domain.mapper;

import com.iot.iotland.domain.entity.Domain;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DomainMapper {
    /**
     * Insert
     * @param domain
     * @return số lượng domain được insert
     */
    int insert(Domain domain);

    /**
     * Update
     * @param domain
     * @return số lượng domain được cập nhật
     */
    int update(Domain domain);

    /**
     * Delete
     * @param domainId
     * @return số lượng domain được xóa
     */
    int deleteById(@Param("domainId") int domainId);

    /**
     * Select all
     * @return list domain
     */
    List<Domain> findAll();

    /**
     * Select by id
     * @param domainId
     * @return domain
     */
    Domain findById(@Param("domainId") int domainId);

    /**
     * Select by userId
     * @param userId
     * @return list domain
     */
    List<Domain> findByUserId(@Param("userId") int userId);

    /**
     * Select by codeIotDomain
     * @param codeIotDomain
     * @return domain
     */
    Domain findByCodeIotDomain(@Param("codeIotDomain") String codeIotDomain);

    /**
     * Select all paged
     * @param offset
     * @param size
     * @return list domain
     */
    List<Domain> findAllPaged(@Param("offset") int offset, @Param("size") int size);

    /**
     * Count all
     * @return số lượng domain
     */
    long countAll();

    /**
     * Find by reference code
     * @param referenceCode
     * @return domain
     */
    Domain findByReference(@Param("referenceCode") String referenceCode);

    Domain findNewDomain();
    
    /** Validation helpers */
    /**
     * Kiểm tra xem id_domain có tồn tại không trước khi update/delete.
     * @param domainId
     * @return true nếu tồn tại
     */
    boolean existsById(@Param("domainId") int domainId);
    
    /**
     * Kiểm tra xem user có domain nào chưa (ví dụ tránh xóa user đang được domain dùng).
     * @param userId
     * @return true nếu tồn tại
     */
    boolean existsByUserId(@Param("userId") int userId);

    /**
     * Kiểm tra mã code_iot_domain đã tồn tại chưa (để validate khi insert hoặc khi gọi getByReference).
     * @param referenceCode
     * @return true nếu tồn tại
     */
//    boolean existsByReference(@Param("referenceCode") String referenceCode);
    
    /**
     * Kiểm tra xem mã code_iot_domain đã tồn tại chưa
     * @param codeIotDomain
     * @return true nếu tồn tại
     */
    boolean existsByCodeIotDomain(@Param("codeIotDomain") String codeIotDomain);

    /**
     * Cập nhật riêng code_iot_domain sau khi insert có domainId
     * @param domainId
     * @param code
     * @return số lượng domain được cập nhật
     */
    int updateCode(@Param("domainId") int domainId, @Param("code") String code);

    /**
     * Đếm số lượng domain theo code_iot_domain
     * @param codeIotDomain
     * @return số lượng domain
     */
    int countByCodeIotDomain(@Param("codeIotDomain") String codeIotDomain);
}
