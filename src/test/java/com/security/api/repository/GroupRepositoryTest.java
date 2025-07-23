package com.security.api.repository;

import com.security.api.entity.Group;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GroupRepositoryTest {

    @Autowired
    private GroupRepository groupRepository;

    @Test
    @DisplayName("Should save and retrieve group by name")
    void testFindByName_existingGroup() {
        Group group = new Group(null, "Developers", "Tech team");
        groupRepository.save(group);

        Optional<Group> foundGroup = groupRepository.findByName("Developers");

        assertThat(foundGroup).isPresent();
        assertThat(foundGroup.get().getName()).isEqualTo("Developers");
        assertThat(foundGroup.get().getDescription()).isEqualTo("Tech team");
    }

    @Test
    @DisplayName("Should return empty Optional when group not found by name")
    void testFindByName_nonExistingGroup() {
        Optional<Group> foundGroup = groupRepository.findByName("NonExistent");

        assertThat(foundGroup).isNotPresent();
    }

    @Test
    @DisplayName("Should retrieve group by name when only one match exists")
    void testFindByName_singleGroupWithUniqueName() {
        Group group = new Group(null, "Analysts", "Finance");
        groupRepository.saveAndFlush(group);

        Optional<Group> result = groupRepository.findByName("Analysts");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Analysts");
        assertThat(result.get().getDescription()).isEqualTo("Finance");
    }


    @Test
    @DisplayName("Should ignore case if findByName is case-insensitive")
    void testFindByName_caseSensitivity() {
        Group group = new Group(null, "Managers", "Admin group");
        groupRepository.save(group);

        Optional<Group> result = groupRepository.findByName("managers");

        assertThat(result).isNotPresent(); // Unless you modify query for case-insensitive
    }
}
