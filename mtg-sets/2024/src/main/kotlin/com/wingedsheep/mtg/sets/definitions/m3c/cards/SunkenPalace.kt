package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SunkenPalace = card("Sunken Palace") {
    colorIdentity = "U"
    typeLine = "Land — Cave"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {U}.\n" +
        "{1}{U}, {T}, Exile seven cards from your graveyard: Add {U}. When you spend this mana to cast a " +
        "spell or activate an ability, copy that spell or ability. You may choose new targets for the " +
        "copy. (Mana abilities can't be copied.)"

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap, Costs.ExileFromGraveyard(7))
        effect = Effects.AddMana(
            Color.BLUE,
            riders = setOf(ManaSpellRider.TriggersWhenSpent(
                spellFilter = GameObjectFilter.Any,
                effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity),
                alsoOnActivation = true,
            )),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e44ee47c-95de-4090-97b6-188585d86b0c.jpg?1783911413"
        ruling("2024-06-07", "The copy is created on the stack, so it's not \"cast\" or \"activated.\" Creating the copy won't cause abilities that trigger when a player casts a spell or activates an ability to trigger.")
        ruling("2024-06-07", "Resolving copies of permanent spells become tokens as they enter the battlefield. These tokens are not considered \"created\" when this happens.")
        ruling("2024-06-07", "The controller of a copy can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
        ruling("2024-06-07", "The copy will have the same targets as the spell or ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If the spell is a permanent spell with targets, such as an Aura, you may also choose a new target for that spell. The new targets must be legal. If, for any target, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2024-06-07", "If the spell or ability that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2024-06-07", "If the spell or ability has damage divided as it was cast or activated, the division can't be changed (although the targets receiving that damage still can). The same is true of spells and abilities that distribute counters.")
        ruling("2024-06-07", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities are activated abilities and will have a colon in their reminder text.")
        ruling("2024-06-07", "A copy is created even if the spell or ability that caused the delayed triggered ability to trigger has been countered by the time that delayed triggered ability resolves. The copy resolves before the original spell.")
        ruling("2024-06-07", "If the spell or ability that's copied has an X whose value was determined as it was cast or activated, the copy will have the same value of X.")
    }
}
