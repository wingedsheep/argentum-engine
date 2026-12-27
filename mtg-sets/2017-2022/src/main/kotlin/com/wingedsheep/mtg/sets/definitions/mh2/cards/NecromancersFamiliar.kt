package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NecromancersFamiliar = card("Necromancer's Familiar") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bird Spirit"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Hellbent — This creature has lifelink as long as you have no cards in hand.\n" +
        "{B}, Discard a card: This creature gains indestructible until end of turn. Tap it."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, Filters.Self)
        condition = Conditions.EmptyHand
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Discard())
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self) then Effects.Tap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Paul Scott Canavan"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4dfb84f-582a-4fe2-9710-8b480a268571.jpg?1783926858"
        ruling("2021-06-18", "You may activate the last ability even if Necromancer's Familiar is already tapped or it has indestructible.")
    }
}
