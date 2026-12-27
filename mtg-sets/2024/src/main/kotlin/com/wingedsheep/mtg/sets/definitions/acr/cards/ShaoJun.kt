package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShaoJun = card("Shao Jun") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Creature — Human Assassin"
    power = 3
    toughness = 3
    oracleText = "Leap Strike — During your turn, Shao Jun has flying and first strike.\n" +
        "Rope Dart — Tap two untapped artifacts you control: Shao Jun deals 1 damage to each opponent."

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = GrantKeyword(Keyword.FLYING, Filters.Self)
    }

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.Self)
    }

    activatedAbility {
        cost = Costs.TapPermanents(2, GameObjectFilter.Artifact)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Stephen Stark"
        flavorText = "\"I shall walk in the darkness and strike swiftly. No one will stop me in my hunt.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/8/085568e5-d622-45ff-9a31-52eaa513ff31.jpg?1783910968"
        ruling("2024-07-05", "You can tap any two untapped artifacts you control to pay the cost of Shao Jun’s last ability, including artifact creatures you haven’t controlled continuously since the beginning of your most recent turn.")
    }
}
