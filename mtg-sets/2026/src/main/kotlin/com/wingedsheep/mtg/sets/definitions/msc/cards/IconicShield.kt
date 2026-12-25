package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IconicShield = card("Iconic Shield") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+2 and has \"Whenever this creature attacks, another target attacking " +
        "creature gains indestructible until end of turn.\" (Damage and effects that say \"destroy\" don't " +
        "destroy it.)\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(1, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val chosen = target(TargetFilter.Creature.attacking().other())
                effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, chosen)
            },
            filter = Filters.EquippedCreature
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "520"
        artist = "Gal Or"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e35881d3-bf69-4e69-8e6b-3d7daf40822b.jpg?1783903106"
    }
}
