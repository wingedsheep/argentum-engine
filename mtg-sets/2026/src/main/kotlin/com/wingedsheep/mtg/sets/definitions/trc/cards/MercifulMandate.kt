package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MercifulMandate = card("Merciful Mandate") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Untap all creatures you control. If it's a combat phase, you may end the combat phase. (Remove " +
        "all attackers and blockers from combat. Exile all spells and abilities from the stack, including " +
        "this spell.)"

    spell {
        effect = Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl) then
            Effects.If(Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false), Effects.May(Effects.EndCombatPhase))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Aaron J. Riley"
        flavorText = "The Federation and the Klingons brought war to Organia's threshold, neither understanding the full telekinetic power of the Organians."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30bfd653-fd11-415e-906d-b005edd3b811.jpg?1793196885"
        ruling("2026-10-07", "Though other spells and abilities that are exiled won't get a chance to resolve, they don't count as being countered.")
        ruling("2026-10-07", "In the rare case that the second main phase is skipped, the game skips to the end step of the ending phase. If that step is also skipped, the game skips straight to the turn's cleanup step. The cleanup step can't be skipped.")
        ruling("2026-10-07", "If any triggered abilities trigger during this process, they're put onto the stack after the game skips to the appropriate phase or step.")
        ruling("2026-10-07", "Ending the combat phase this way means the following things happen in order: (1) All spells and abilities on the stack are exiled. This includes spells and abilities that can't be countered. (2) State-based actions are performed. No player gets priority, and no triggered abilities are put onto the stack. (3) The current phase and step ends. The game skips straight to the second main phase. As this happens, all attacking and blocking creatures are removed from combat and effects that last \"until end of combat\" expire. (In some unusual cases involving additional combats and main phases, the game may skip straight to the next combat, a third or subsequent postcombat main phase, or the end step.)")
        ruling("2026-10-07", "If you choose to end the combat phase and it's not already the end of combat step, any \"at end of combat\" triggered abilities won't get the chance to trigger that combat because the end of combat step is skipped.")
    }
}
