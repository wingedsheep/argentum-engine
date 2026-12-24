package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GoldwardensGambit = card("Goldwardens' Gambit") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Affinity for Equipment (This spell costs {1} less to cast for each Equipment you control.)\n" +
        "Create five 2/2 red Rebel creature tokens. They gain haste until end of turn. For each of those " +
        "tokens, you may attach an Equipment you control to it."

    keywordAbility(KeywordAbility.AffinityForSubtype(Subtype.EQUIPMENT))

    spell {
        val equipment = GameObjectFilter.Permanent.withSubtype(Subtype.EQUIPMENT).youControl()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 5,
            creatureTypes = setOf("Rebel"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/a/4/a41eb9df-d8b4-4697-a759-886faf16754d.jpg?1783918169"
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.Pipeline {
                val chosen = selectTarget(
                    TargetObject(filter = TargetFilter(equipment), optional = true),
                    nonTargeting = true,
                    prompt = "You may choose an Equipment to attach to this Rebel"
                )
                run(Effects.AttachTargetEquipmentToCreature(chosen.asTarget, EffectTarget.IterationEntity))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Manuel Castañón"
        flavorText = "At Neyali's command, they took position. At Otharri's signal, they struck."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cb7f413-f9b9-4b1c-898a-c49c571613f0.jpg?1783918159"
        ruling("2023-02-04", "You choose which Equipment to attach to each token, then attach those Equipment all at once. You can't move the same Equipment around to each of the tokens as the ability resolves.")
    }
}
