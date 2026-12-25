package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UnboundFlourishing = card("Unbound Flourishing") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a permanent spell with a mana cost that contains {X}, double the value of X.\n" +
        "Whenever you cast an instant or sorcery spell or activate an ability, if that spell's mana cost " +
        "or that ability's activation cost contains {X}, copy that spell or ability. You may choose new " +
        "targets for the copy."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Permanent.hasXInManaCost())
        effect = Effects.DoubleSpellX()
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.casts(GameObjectFilter.InstantOrSorcery.hasXInManaCost()),
            Triggers.you.activatesAbility(requireXInCost = true)
        )
        effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "189"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f594d07-932e-4fe6-832d-d0a0be3530aa.jpg?1783933087"
        ruling("2019-06-14", "If the value chosen for X is 0, Unbound Flourishing will double the value to 0 for permanent spells, and copy other spells and abilities.")
        ruling("2019-06-14", "The copy has the same value of X.")
        ruling("2019-06-14", "If the spell or ability that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2019-06-14", "A copy is created even if the spell or ability that caused Unbound Flourishing's ability to trigger has been countered by the time that ability resolves. The copy resolves before the original spell.")
        ruling("2019-06-14", "Spells with additional costs that include {X} won't be affected by Unbound Flourishing. {X} must be in the spell's mana cost.")
        ruling("2019-06-14", "If a permanent has an ability that triggers when it's cast and that references the value of X, you choose whether to double the value of X before or after that ability resolves.")
        ruling("2019-06-14", "The copy will have the same targets as the spell or ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2019-06-14", "Unbound Flourishing raises the value of X for permanent spells, but you don't pay any more mana.")
        ruling("2019-06-14", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities are activated abilities and will have a colon in their reminder text. Triggered abilities (starting with \"when,\" \"whenever,\" or \"at\") that ask a player to pay {X} aren't copied.")
        ruling("2019-06-14", "The copy that Unbound Flourishing's ability creates is created on the stack, so it's not \"cast\" or \"activated.\" Abilities that trigger when a player casts a spell or activates an ability won't trigger.")
        ruling("2019-06-14", "If you control two Unbound Flourishings, the value of X for permanent spells will be multiplied by four. If you control three, it will be multiplied by eight, and so on. On the other hand, spells and abilities that include {X} will only be copied twice if you control two Unbound Flourishings, three times if you control three, and so on.")
        ruling("2019-06-14", "An ability with a cost that includes X, but not the mana symbol {X}, won't be copied.")
        ruling("2019-06-14", "Unbound Flourishing's ability will copy any instant spell, sorcery spell, or activated ability whose mana cost or activation cost contains {X}, not just one with targets.")
        ruling("2019-06-14", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
    }
}
