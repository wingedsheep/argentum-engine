package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RotwidowPack = card("Rotwidow Pack") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Spider"
    power = 2
    toughness = 4
    oracleText = "Reach\n" +
        "{3}{B}{G}, Exile a creature card from your graveyard: Create a 1/2 green Spider creature token with reach, then each opponent loses 1 life for each Spider you control."

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}{G}"), Costs.ExileFromGraveyard(1, GameObjectFilter.Creature))
        effect = Effects.CreateToken(
            power = 1, toughness = 2, count = 1,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Spider"),
            keywords = setOf(Keyword.REACH)
        ) then Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Spider")).count(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "212"
        artist = "Kev Walker"
        flavorText = "For each one you see, ten see you."
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cda35eb-ae42-43be-9015-3c468c7ebede.jpg?1783933080"
    }
}
