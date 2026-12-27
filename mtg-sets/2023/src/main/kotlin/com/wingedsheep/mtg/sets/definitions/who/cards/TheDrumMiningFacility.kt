package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheDrumMiningFacility = card("The Drum, Mining Facility") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "Whenever you roll the planar die, creatures you control get +1/+1 and gain haste until end of turn.\nWhenever chaos ensues, end the turn. (Exile all spells and abilities from the stack. The player whose turn it is discards down to their maximum hand size. Damage wears off, and \"this turn\" and \"until end of turn\" effects end.)"

    triggeredAbility {
        trigger = VariantTriggers.planarDieRolled()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) { creature ->
            Effects.ModifyStats(1, 1, creature) then Effects.GrantKeyword(Keyword.HASTE, creature)
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.EndTheTurn
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "581"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fdb7dca-017a-49a7-b8de-4a8ccf7ac679.jpg?1783914468"
        ruling("2023-10-13", "Any \"at the beginning of the next end step\" triggered abilities won't get the chance to trigger that turn because the end step is skipped. Those abilities will trigger at the beginning of the end step of the next turn.")
        ruling("2023-10-13", "Ending the turn this way means the following things happen in order: 1) All spells and abilities on the stack are exiled. This includes spells and abilities that can't be countered. 2) If there are any attacking and blocking creatures, they're removed from combat. 3) State-based actions are checked. No player gets priority, and no triggered abilities are put onto the stack. 4) The current phase and/or step ends. The game skips straight to the cleanup step. 5) The cleanup step happens in its entirety.")
        ruling("2023-10-13", "Though other spells and abilities that are exiled won't get a chance to resolve, they don't count as being countered.")
        ruling("2023-10-13", "If any triggered abilities do trigger during this process, they're put onto the stack during the cleanup step. If this happens, players will have a chance to cast spells and activate abilities, then there will be another cleanup step before the turn is over.")
    }
}
