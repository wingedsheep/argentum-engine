package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MegaFlare = card("Mega Flare") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Kicker {3}{R}{R}\n" +
        "If this spell was kicked, create a 6/6 red Dragon creature token with flying.\n" +
        "For each opponent, choose up to one target creature that player controls. Mega Flare deals damage " +
        "equal to the greatest power among creatures you control to each of the chosen creatures."

    keywordAbility(KeywordAbility.kicker("{3}{R}{R}"))

    spell {
        target = TargetObject(
            filter = TargetFilter.CreatureOpponentControls,
            unlimited = true, differentControllers = true
        )
        effect = Effects.If(Conditions.WasKicked,
            Effects.CreateToken(
                power = 6, toughness = 6, colors = setOf(Color.RED),
                creatureTypes = setOf("Dragon"), keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/7/c/7c66280f-287b-4294-9984-32484de2568a.jpg?1783935826"
            )
        ) then Effects.ForEachTarget(
            Effects.DealDamage(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower(), EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "456"
        artist = "Erion Makuo"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daecaf9c-f327-435a-963b-a4631b6cca5c.jpg?1783904652"
        ruling("2025-10-02", "Use the greatest power among creatures you control as Mega Flare resolves to determine how much damage is dealt.")
    }
}
