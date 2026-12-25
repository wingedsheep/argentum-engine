package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Interdict = card("Interdict") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target activated ability from an artifact, creature, enchantment, or land. That " +
        "permanent's activated abilities can't be activated this turn. (Mana abilities can't be targeted.)\n" +
        "Draw a card."

    spell {
        val sources = GameObjectFilter(cardPredicates = listOf(
            CardPredicate.Or(listOf(CardPredicate.IsArtifact, CardPredicate.IsCreature, CardPredicate.IsEnchantment, CardPredicate.IsLand))
        )).onBattlefield()
        val ability = target(TargetFilter.ActivatedAbilityOnStack.abilitySourceMatches(sources))
        effect = Effects.Pipeline {
            val source = storeEntity(EffectTarget.SourceOfAbility(ability))
            run(Effects.CounterAbility())
            run(Effects.GrantStaticAbility(
                PreventActivatedAbilities(GameObjectFilter.Permanent.sourceItself()),
                source.asTarget,
                gainsAbility = false
            ))
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Jeff Laubenstein"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3442c919-73b9-4d29-a014-87293f456325.jpg?1783946655"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2004-10-04", "This card targets the ability, and not the permanent itself.")
    }
}
