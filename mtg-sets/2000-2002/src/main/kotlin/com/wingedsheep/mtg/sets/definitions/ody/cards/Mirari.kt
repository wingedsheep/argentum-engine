package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Mirari = card("Mirari") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "Whenever you cast an instant or sorcery spell, you may pay {3}. If you do, copy that spell. You " +
        "may choose new targets for the copy."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.MayPay(cost = ManaCost.parse("{3}"), then = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "303"
        artist = "Donato Giancola"
        flavorText = "\"It offers you what you want, not what you need.\"\n—Braids, dementia summoner"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cbaad4f-fb66-4e56-b383-32f55552c8b2.jpg?1783945203"
        ruling("2004-10-04", "If the spell is countered before the triggered ability resolves, then the ability will make a copy of how the spell looked right before it was countered.")
        ruling("2004-10-04", "You are not required to choose new targets. If you do choose, then the targets must be legal. If you don’t change them, the spell is placed on the stack whether or not the targets are legal. The legality of the targets is always checked on resolution of the spell, so the spell may be countered at that time if all of its targets are illegal.")
        ruling("2004-10-04", "It triggers once per spell, so you can’t get multiple copies of a spell using this card. And since this card is legendary, you can’t control more than one.")
        ruling("2004-10-04", "The copy is not “cast” so it will not trigger anything that triggers on a spell being cast.")
        ruling("2004-10-04", "Everything about the original spell is copied, including any decisions made on announcement, such as whether it was kicked or its Buyback cost was paid. Effects on the spell, such as Sleight of Mind or Flashback, are not copied.")
        ruling("2004-10-04", "You choose whether or not to pay when the triggered ability resolves.")
        ruling("2004-10-04", "If the copied spell requires a target and there are no legal targets, then the copy has the same target (which should be illegal) as the original.")
    }
}
