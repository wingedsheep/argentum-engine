package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.references.Player

val StaffOfTitania = card("Staff of Titania") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +X/+X, where X is the number of Forests you control.\n" +
        "Whenever equipped creature attacks, create a 1/1 green Forest Dryad land creature token. (It's " +
        "affected by summoning sickness.)\n" +
        "Equip {3}"

    val forests = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Forest")).count()

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, forests, forests)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.CreateForestDryad()
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Samuel Perin"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5b765f3-e59e-4af1-bac5-e50797f8629f.jpg?1783919713"
        ruling("2022-10-14", "Forest is a land subtype. Dryad is a creature subtype. If an effect causes the token to have a different land subtype, that won't affect its creature subtypes (or color), and vice versa.")
    }
}
