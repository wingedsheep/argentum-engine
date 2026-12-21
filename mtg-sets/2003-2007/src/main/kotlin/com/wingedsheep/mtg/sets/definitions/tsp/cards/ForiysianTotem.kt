package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Foriysian Totem
 * {3}
 * Artifact
 * {T}: Add {R}.
 * {4}{R}: This artifact becomes a 4/4 red Giant artifact creature with trample until end of turn.
 * As long as this artifact is a creature, it can block an additional creature each combat.
 *
 * The animation is the Keyrune shape (`addTypes` restates the printed "artifact creature"). The
 * extra block is Two-Headed Giant of Foriys' [CanBlockAdditionalForCreatureGroup] on
 * [GroupFilter.source], wrapped in a [ConditionalStaticAbility] on `SourceMatches(Creature)` —
 * `GroupFilter.source()` matches any permanent, so the condition is what keeps the grant off the
 * unanimated artifact. It is judged over the projection built so far, so it sees the layer-4
 * creature type the activation adds.
 */
val ForiysianTotem = card("Foriysian Totem") {
    manaCost = "{3}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{T}: Add {R}.\n" +
        "{4}{R}: This artifact becomes a 4/4 red Giant artifact creature with trample until end of turn.\n" +
        "As long as this artifact is a creature, it can block an additional creature each combat."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{4}{R}")
        effect = Effects.BecomeCreature(
            power = 4,
            toughness = 4,
            keywords = setOf(Keyword.TRAMPLE),
            creatureTypes = setOf("Giant"),
            addTypes = setOf("ARTIFACT"),
            colors = setOf(Color.RED.name),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = CanBlockAdditionalForCreatureGroup(
                count = 1,
                filter = GroupFilter.source(),
            ),
            condition = Conditions.SourceMatches(GameObjectFilter.Creature),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "254"
        artist = "Anson Maddocks"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45cba87d-3c8c-4f38-bdd8-51072ba6365b.jpg?1783943198"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2006-09-25", "The third ability normally lets Foriysian Totem block two creatures. If another effect also lets it block an additional creature, the effects are cumulative.")
        ruling("2006-09-25", "If an effect says Foriysian Totem can't block, then it can't block any creatures.")
    }
}
