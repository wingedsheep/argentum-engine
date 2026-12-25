package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FieldTestedFryingPan = card("Field-Tested Frying Pan") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a Food token, then create a 1/1 white Halfling creature token " +
        "and attach this Equipment to it.\n" +
        "Equipped creature has \"Whenever you gain life, this creature gets +X/+X until end of turn, where " +
        "X is the amount of life you gained.\"\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateFood() then Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Halfling"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/b/b/bbd9ff58-4d38-4d34-9dfc-6f788830297e.jpg?1783916062"
        ) then Effects.AttachEquipment(CollectionSlot.CreatedTokens.asTarget)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.gainsLife(),
                effect = Effects.ModifyStats(DynamicAmounts.triggerLifeGained(), DynamicAmounts.triggerLifeGained(), EffectTarget.Self)
            ),
            filter = Filters.EquippedCreature
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d770a59-1c54-407e-9c58-8d8b6f44c90a.jpg?1783916036"
        ruling("2023-06-16", "No player may take any actions between the time you create the Halfling token and the time Field-Tested Frying Pan becomes attached to it.")
        ruling("2023-06-16", "If the triggered ability causes more than one creature token to be created (due to an effect such as that of Doubling Season), Field-Tested Frying Pan becomes attached to one of them of your choice.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
