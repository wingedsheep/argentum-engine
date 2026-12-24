package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DrachNyen = card("Drach'Nyen") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Echo of the First Murder — When Drach'Nyen enters, exile up to one target creature.\n" +
        "Daemon Sword — Equipped creature has menace and gets +X/+0, where X is the exiled card's power.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.ExileLinkedToSource(t)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EquippedCreature,
            powerBonus = DynamicAmounts.powerOf(EffectTarget.LinkedExiledCard(0)),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Artur Nakhodkin"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41de390d-5c16-4e83-9c09-4e55fcb8c8e8.jpg?1783920855"
        ruling("2022-10-07", "If more than one card is exiled by Drach'Nyen, usually because its triggered ability was copied one or more times, X is the total power of the exiled cards.")
        ruling("2022-10-07", "If the exiled card's power is determined by a characteristic-defining ability, usually denoted by a \"*\" in the power/toughness box, that ability applies in exile and should be used to determine the value of X.")
        ruling("2022-10-07", "If the exiled card doesn't have a printed power, perhaps because it was a noncreature permanent that was only a creature on the battlefield due to another effect, X is 0.")
    }
}
