package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Joraga Bard
 * {3}{G}
 * Creature — Elf Rogue Bard Ally
 * 1/4
 * Whenever this creature or another Ally you control enters, you may have Ally creatures you control
 * gain vigilance until end of turn.
 *
 * Same shape as Highland Berserker: an Ally-filtered enters trigger (fires on its own arrival too),
 * optional, granting vigilance to the Ally creatures you control on resolution.
 */
val JoragaBard = card("Joraga Bard") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Rogue Bard Ally"
    power = 1
    toughness = 4
    oracleText = "Whenever this creature or another Ally you control enters, you may have Ally creatures " +
        "you control gain vigilance until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.VIGILANCE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl()),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "166"
        artist = "Volkan Baǵa"
        flavorText = "Adventuring bards recite *Chanter's Epics*, never-ending tales that keep their " +
            "comrades' minds alert to danger."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b53f5a5f-d851-4ceb-96e7-9ba216062072.jpg?1783942135"
    }
}
