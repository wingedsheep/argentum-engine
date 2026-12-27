package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GingerQueenOfSweets = card("Ginger, Queen of Sweets") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Food Noble"
    power = 6
    toughness = 4
    oracleText = "When Ginger enters, you become the monarch.\n" +
        "{2}, {T}, Sacrifice Ginger: You gain 6 life.\n" +
        "At the beginning of each upkeep, if you're the monarch, create a Gingerbrute token. (It's a {1} " +
        "1/1 Food Golem artifact creature with haste, \"{1}: This token can't be blocked this turn except " +
        "by creatures with haste,\" and \"{2}, {T}, Sacrifice this token: You gain 3 life.\")"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.GainLife(6)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouAreTheMonarch
        effect = Effects.CreateToken(
            name = "Gingerbrute",
            imageUri = "https://cards.scryfall.io/normal/front/d/c/dc2dff97-a68b-497f-a004-1e14ba5116ea.jpg?1792371861",
            manaCost = ManaCost.parse("{1}"),
            templateSource = TokenTemplateSource.NOT_PRINTED,
            power = 1, toughness = 1,
            artifactToken = true,
            creatureTypes = setOf("Food", "Golem"),
            keywords = setOf(Keyword.HASTE),
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.GrantCantBeBlockedExceptBy(EffectTarget.Self, GameObjectFilter.Creature.withKeyword(Keyword.HASTE))
                },
                grantedActivatedAbility {
                    cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
                    effect = Effects.GainLife(3)
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Arif Wijaya"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4ff6bf9-89a9-4c2a-84a2-d4ceb7168adf.jpg?1790343341"
        ruling("2026-08-21", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2026-08-21", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2026-08-21", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2026-08-21", "Ginger's last ability creates a token that's a copy of the card Gingerbrute in the Oracle card reference. Official text for Gingerbrute can be found using the Gatherer card database at Gatherer.Wizards.com.")
        ruling("2026-08-21", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2026-08-21", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
    }
}
