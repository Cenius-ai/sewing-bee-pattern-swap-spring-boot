package swap.sewingbee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import swap.sewingbee.repository.PatternRepository;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** F2 / F3 / F5: catalogue filtering, pattern CRUD and owner scoping. */
class PatternCatalogueTest extends WebTestSupport {

    @Autowired
    private PatternRepository patterns;

    @Test
    void sizeFilterKeepsOnlyPatternsWhoseRangeBracketsTheRequestedSize() throws Exception {
        mockMvc.perform(get("/patterns").param("size", "26"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cashmerette Harrison shirt")))
                .andExpect(content().string(not(containsString("Grainline Archer shirt"))))
                .andExpect(content().string(containsString("patterns match")));
    }

    @Test
    void garmentTypeAndKeywordCombineAndSurviveInTheQueryString() throws Exception {
        mockMvc.perform(get("/patterns").param("type", "DRESS").param("q", "Deer"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Deer &amp; Doe Myosotis dress")))
                .andExpect(content().string(not(containsString("Deer &amp; Doe Sirocco jumpsuit"))))
                .andExpect(content().string(containsString("value=\"DRESS\" selected")));
    }

    @Test
    void aFilterCombinationWithNoMatchesOffersToClearTheFilters() throws Exception {
        mockMvc.perform(get("/patterns").param("size", "30").param("type", "COAT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No patterns match those filters")))
                .andExpect(content().string(containsString("Clear the filters")));
    }

    @Test
    void anInvalidSizeFilterIsIgnoredWithANotice() throws Exception {
        mockMvc.perform(get("/patterns").param("size", "not-a-number"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("not a number")))
                .andExpect(content().string(containsString("Grainline Archer shirt")));
    }

    @Test
    void fibreFilterNarrowsTheFabricCatalogue() throws Exception {
        mockMvc.perform(get("/fabric").param("fibre", "LINEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Linen shirting offcuts")))
                .andExpect(content().string(not(containsString("Wool suiting remnants"))))
                .andExpect(content().string(containsString("bundles match")));
    }

    @Test
    void creatingAPatternPutsItInTheCatalogueAndOnTheOwnersDashboard() throws Exception {
        MockHttpSession session = loginAsCenius();
        mockMvc.perform(post("/patterns").session(session).with(csrf())
                        .param("title", "Catalogue create test dress")
                        .param("designer", "Test Atelier")
                        .param("garmentType", "DRESS")
                        .param("sizeFrom", "6")
                        .param("sizeTo", "18")
                        .param("condition", "LIKE_NEW")
                        .param("description", "Created by the integration suite."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/patterns/*"));

        mockMvc.perform(get("/patterns").param("q", "Catalogue create test dress"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Catalogue create test dress")));

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Catalogue create test dress")));
    }

    @Test
    void aBackwardsSizeRangeComesBackAsAFieldErrorWithTheTypedValuesKept() throws Exception {
        MockHttpSession session = loginAsCenius();
        mockMvc.perform(post("/patterns").session(session).with(csrf())
                        .param("title", "Backwards range dress")
                        .param("garmentType", "DRESS")
                        .param("sizeFrom", "20")
                        .param("sizeTo", "10")
                        .param("condition", "GOOD"))
                .andExpect(status().isOk())
                .andExpect(view().name("pattern-form"))
                .andExpect(model().attributeHasFieldErrors("form", "sizeTo"))
                .andExpect(content().string(containsString("largest size must be")))
                .andExpect(content().string(containsString("value=\"20\"")));

        mockMvc.perform(get("/patterns").param("q", "Backwards range dress"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No patterns match those filters")));
    }

    @Test
    void anotherMembersPatternCannotBeEditedOrDeleted() throws Exception {
        MockHttpSession session = loginAsCenius();
        // pattern 4 belongs to Rosie Hallett in the seed data
        mockMvc.perform(get("/patterns/4/edit").session(session))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/patterns/4").session(session).with(csrf())
                        .param("title", "Hijacked title")
                        .param("garmentType", "DRESS")
                        .param("sizeFrom", "8")
                        .param("sizeTo", "16")
                        .param("condition", "GOOD"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/patterns/4/delete").session(session).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void editingYourOwnPatternUpdatesTheDetailPage() throws Exception {
        MockHttpSession session = loginAsCenius();
        mockMvc.perform(post("/patterns").session(session).with(csrf())
                        .param("title", "Edit target blouse")
                        .param("garmentType", "TOP")
                        .param("sizeFrom", "8")
                        .param("sizeTo", "16")
                        .param("condition", "GOOD"))
                .andExpect(status().is3xxRedirection());

        var pattern = patterns.findAll().stream()
                .filter(p -> p.getTitle().equals("Edit target blouse"))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/patterns/" + pattern.getId()).session(session).with(csrf())
                        .param("title", "Edit target blouse, reworked")
                        .param("garmentType", "TOP")
                        .param("sizeFrom", "8")
                        .param("sizeTo", "20")
                        .param("condition", "LIKE_NEW"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/patterns/" + pattern.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Edit target blouse, reworked")))
                .andExpect(content().string(containsString("8 – 20")));
    }
}
