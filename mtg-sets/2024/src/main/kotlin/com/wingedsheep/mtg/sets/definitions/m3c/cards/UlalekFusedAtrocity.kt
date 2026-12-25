package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UlalekFusedAtrocity = card("Ulalek, Fused Atrocity") {
    manaCost = "{C/W}{C/U}{C/B}{C/R}{C/G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Eldrazi"
    power = 2
    toughness = 5
    oracleText = "Devoid (This card has no color.)\n" +
        "Whenever you cast an Eldrazi spell, you may pay {C}{C}. If you do, copy all spells you control, " +
        "then copy all other activated and triggered abilities you control. You may choose new targets for " +
        "the copies. (Mana abilities can't be copied.)"

    keywords(Keyword.DEVOID)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Eldrazi"))
        effect = Effects.MayPay(ManaCost.parse("{C}{C}"), Effects.Pipeline {
            val spells = gather(CardSource.FromZone(Zone.STACK, Player.You, stackSpells = true))
            val abilities = gather(CardSource.FromZone(Zone.STACK, Player.You, stackSpells = false, excludeResolving = true))
            run(Effects.ForEachInCollection(spells, Effects.CopyTargetSpell(EffectTarget.IterationEntity)))
            run(Effects.ForEachInCollection(abilities, Effects.CopyTargetSpellOrAbility(EffectTarget.IterationEntity)))
        })
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Alex Konstad"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdad1b0e-d3cc-4d76-ae7e-fee12558cf2c.jpg?1783911439"
        ruling("2024-06-07", "The controller of a copy can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
        ruling("2024-06-07", "If the spell or ability that's copied has damage divided as it was cast or activated, the division can't be changed (although the targets receiving that damage still can). The same is true of spells and abilities that distribute counters.")
        ruling("2024-06-07", "If the spell or ability that's copied has an X whose value was determined as it was cast or activated, the copy will have the same value of X.")
        ruling("2024-06-07", "Resolving copies of permanent spells become tokens as they enter the battlefield. These tokens are not considered \"created\" when this happens.")
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "Each copy will have the same targets as the spell or ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If the spell is a permanent spell with targets, such as an Aura, you may also choose a new target for that spell. The new targets must be legal. If, for any target, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2024-06-07", "Ulalek must be on the battlefield in order for its triggered ability to trigger. Casting Ulalek itself won't cause that ability to trigger.")
        ruling("2024-06-07", "The copies are created on the stack, so they're not \"cast\" or \"activated.\" Creating the copies won't cause abilities that trigger when a player casts a spell or activates an ability to trigger. Abilities of copied spells that say \"When you cast [this spell]\" won't trigger.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "If the spell or ability that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
    }
}
