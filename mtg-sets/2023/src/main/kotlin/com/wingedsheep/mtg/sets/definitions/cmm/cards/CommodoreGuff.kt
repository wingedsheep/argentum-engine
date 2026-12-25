package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CommodoreGuff = card("Commodore Guff") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Planeswalker — Guff"
    oracleText = "At the beginning of your end step, put a loyalty counter on another target planeswalker you " +
        "control.\n" +
        "+1: Create a 1/1 red Wizard creature token with \"{T}: Add {R}. Spend this mana only to cast a " +
        "planeswalker spell.\"\n" +
        "−3: You draw X cards and Commodore Guff deals X damage to each opponent, where X is the number of " +
        "planeswalkers you control.\n" +
        "Commodore Guff can be your commander."

    startingLoyalty = 5

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.Planeswalker.youControl().other())
        effect = Effects.AddCounters(CounterType.LOYALTY, 1, t)
    }

    loyaltyAbility(1) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.RED),
            creatureTypes = setOf("Wizard"),
            activatedAbilities = listOf(grantedActivatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = Effects.AddMana(Color.RED, restriction = ManaRestriction.CardTypeSpellsOrAbilitiesOnly(CardType.PLANESWALKER))
            }),
            imageUri = "https://cards.scryfall.io/normal/front/4/d/4de5b65c-00c7-415a-92f3-cd1177372956.jpg?1783915230"
        )
    }

    loyaltyAbility(-3) {
        val count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Planeswalker).count()
        effect = Effects.DrawCards(count) then Effects.DealDamage(count, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "706"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92870fc6-a6bc-4198-bb31-397e07e0e835.jpg?1783915490"
        ruling("2023-07-28", "The value of X is determined as Commodore Guff's third ability resolves.")
    }
}
