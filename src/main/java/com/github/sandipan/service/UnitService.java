package com.github.sandipan.service;

import com.github.sandipan.common.filter.SearchRequest;
import com.github.sandipan.common.filter.QuerySpecification;
import com.github.sandipan.dto.mapper.UnitReqMapper;
import com.github.sandipan.dto.request.UnitRequest;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.dto.response.UnitResponse;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.Unit;
import com.github.sandipan.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.github.sandipan.common.ApplicationConstants.*;
import static org.apache.commons.text.WordUtils.capitalizeFully;

/**
 * Service used for adding, updating, removing and fetching units
 */
@Slf4j(topic = "UnitService")
@Service
@RequiredArgsConstructor
public class UnitService {

    private final UnitRepository unitRepository;
    private final UnitReqMapper UnitReqMapper;

    /**
     * Fetches a unit by the given id
     *
     * @param id
     * @return
     */
    public UnitResponse findById(Long id) {
        return unitRepository.findById(id)
                .map(UnitResponse::new)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_UNIT);
                    return new NoSuchElementFoundException(NOT_FOUND_UNIT);
                });
    }

    /**
     * Fetches all units based on the given filter parameters
     *
     * @param request
     * @return Paginated unit data
     */
    @Transactional(readOnly = true)
    public Page<UnitResponse> findAll(SearchRequest request) {
        final QuerySpecification<Unit> specification = new QuerySpecification<>(request);
        final Pageable pageable = QuerySpecification.getPageable(request.getPage(), request.getSize());
        final Page<UnitResponse> units = unitRepository.findAll(specification, pageable)
                .map(UnitResponse::new);
        if (units.isEmpty()) {
            log.error(NOT_FOUND_RECORD);
            throw new NoSuchElementFoundException(NOT_FOUND_RECORD);
        }
        return units;
    }

    /**
     * Creates a new unit using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse create(UnitRequest request) {
        if (unitRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_UNIT);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_UNIT);
        }
        final Unit unit = UnitReqMapper.toEntity(request);
        unitRepository.save(unit);
        return CommandResponse.builder().id(unit.getId()).build();
    }

    /**
     * Updates unit using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse update(UnitRequest request) {
        final Unit unit = unitRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_UNIT);
                    return new NoSuchElementFoundException(NOT_FOUND_UNIT);
                });

        if (unitRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_UNIT);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_UNIT);
        }
        unit.setName(capitalizeFully(request.getName()));
        unitRepository.save(unit);
        return CommandResponse.builder().id(unit.getId()).build();
    }

    /**
     * Deletes unit by the given id if exists
     *
     * @param id
     * @return
     */
    public void deleteById(Long id) {
        final Unit unit = unitRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_UNIT);
                    return new NoSuchElementFoundException(NOT_FOUND_UNIT);
                });
        //check if exists
        if(unit.getId()!=null)
         unitRepository.delete(unit);
        else throw new NoSuchElementFoundException("element does not exists");
    }
}
