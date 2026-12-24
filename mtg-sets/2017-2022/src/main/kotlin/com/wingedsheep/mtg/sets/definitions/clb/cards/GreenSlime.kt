package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreenSlime = card("Green Slime") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, counter target activated or triggered ability from an artifact or " +
        "enchantment source. If a permanent's ability is countered this way, destroy that permanent.\n" +
        "Foretell {G} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack.withCardPredicate(CardPredicate.AbilitySourceMatches(GameObjectFilter.Artifact or GameObjectFilter.Enchantment)))
        effect = Effects.IfYouDo(Effects.CounterAbility(), Effects.Destroy(EffectTarget.SourceOfAbility(t)), successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.COUNTERED_ABILITY))
    }

    keywordAbility(KeywordAbility.foretell("{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "636"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f700972f-2c26-443b-9af0-72a4b5d4d723.jpg?1783922525"
        ruling("2022-06-10", "Casting a foretold card from exile follows the timing rules for that card. If you foretell Green Slime (or an instant card), you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant (or doesn't have flash), you'll have to wait until your next turn to cast it.")
        ruling("2022-06-10", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2022-06-10", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2022-06-10", "Triggered abilities use the word “when,” “whenever,” or “at.” They're often written as “[Trigger condition], [effect].”")
        ruling("2022-06-10", "Mana abilities don't use the stack and can't be responded to, so they cannot be countered this way.")
        ruling("2022-06-10", "Activated abilities contain a colon. They're generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
