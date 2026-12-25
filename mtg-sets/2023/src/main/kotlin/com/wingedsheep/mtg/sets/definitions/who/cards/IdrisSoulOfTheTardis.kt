package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IdrisSoulOfTheTardis = card("Idris, Soul of the TARDIS") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Incarnation"
    power = 3
    toughness = 3
    oracleText = "Vanishing 3\n" +
        "Imprint — When Idris enters, exile another artifact you control until Idris leaves the battlefield.\n" +
        "Idris has all activated and triggered abilities of the exiled card and gets +X/+X, where X is the " +
        "exiled card's mana value."

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val artifact = chooseExactly(1, gather(GameObjectFilter.Artifact.youControl(), excludeSelf = true), useTargetingUI = true)
            ifNotEmpty(artifact) {
                run(Effects.MoveUntilSourceLeaves(artifact.asTarget, Zone.EXILE))
                run(Effects.RecordChosenLinkedExile(gather(CardSource.FromLinkedExile(1))))
            }
        }
    }

    staticAbility {
        ability = HasAbilitiesOfChosenLinkedExiledCard()
    }

    staticAbility {
        ability = GrantDynamicStats(powerBonus = DynamicAmounts.manaValueOf(EffectTarget.LinkedExiledCard()), toughnessBonus = DynamicAmounts.manaValueOf(EffectTarget.LinkedExiledCard()), filter = GroupFilter.source())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Manuel Castañón"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0018c07-73dc-4762-ad55-78b18f885877.jpg?1783914635"
        ruling("2023-10-13", "Triggered abilities use the word \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition], [effect].\" Some keyword abilities, such as prowess, are triggered abilities and will have \"when,\" \"whenever,\" or \"at\" in their reminder text.")
        ruling("2023-10-13", "If the exiled card has an {X} in its mana cost, the value of X is 0 when determining that card's mana value.")
        ruling("2023-10-13", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities, like equip, are activated abilities and they have colons in their reminder text.")
    }
}
