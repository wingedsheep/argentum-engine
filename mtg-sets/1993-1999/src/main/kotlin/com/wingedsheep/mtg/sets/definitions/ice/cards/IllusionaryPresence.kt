package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IllusionaryPresence = card("Illusionary Presence") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 2
    oracleText = "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your upkeep, choose a land type. This creature gains landwalk of the chosen " +
        "type until end of turn. (It can't be blocked as long as defending player controls a land of that " +
        "type.)"

    cumulativeUpkeep(ManaCost.parse("{U}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.LAND_TYPE)
            run(Effects.GrantStaticAbility(
                CantBeBlockedIfDefenderControls(
                    GameObjectFilter.Land.withSubtypeFromVariable(type),
                    landwalk = true
                ),
                EffectTarget.Self
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Kaja Foglio"
        flavorText = "\"We could feel the Shaman's power, as surely as we felt the storm.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa31efed-4a11-4f59-a623-bac45d20091d.jpg?1783947514"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2005-11-01", "Can only give landwalk of land sub-types that exist (so you can no longer give \"Island of Wak-Wak walk\").")
        ruling("2005-11-01", "Can't give Snow landwalk, because Snow is supertype, not a subtype.")
    }
}
