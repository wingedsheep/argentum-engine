package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BiggerOnTheInside = card("Bigger on the Inside") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or land\n" +
        "Enchanted permanent has \"{T}: Target player adds two mana of any one color. The next spell they " +
        "cast this turn has cascade.\" (When they cast their next spell, they exile cards from the top of " +
        "their library until they exile a nonland card that costs less. They may cast it without paying " +
        "its mana cost. They put the exiled cards on the bottom in a random order.)"

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Land))

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                target(Targets.Player)
                effect = Effects.ForEachPlayer(
                    Player.TargetPlayer,
                    Effects.AddAnyColorMana(2) then Effects.GrantNextSpellKeyword(Keyword.CASCADE)
                )
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Tatiana Veryayskaya"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d1178ac-35b9-4086-8ad4-6c629d976ce2.jpg?1783914640"
        ruling("2023-10-13", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2023-10-13", "You exile the cards face up. All players will be able to see them.")
        ruling("2023-10-13", "If a spell has multiple instances of cascade, each one triggers separately.")
        ruling("2023-10-13", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2023-10-13", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2023-10-13", "As the activated ability resolves, it creates a continuous effect that won't begin to apply until the targeted player starts casting a spell this turn. It applies to that spell and the timestamp of that effect is the time that the spell was put on the stack.")
        ruling("2023-10-13", "The mana value of a split card is determined by the combined mana cost of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2023-10-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2023-10-13", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2023-10-13", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-10-13", "Some cards, such as modal double-faced cards or adventurer cards, can be cast as one of two different spells, each with different mana costs. If the card you're casting as the cascade ability resolves is one of those cards, you may choose to cast it as either of those spells that has a lower mana value than the spell with cascade.")
    }
}
