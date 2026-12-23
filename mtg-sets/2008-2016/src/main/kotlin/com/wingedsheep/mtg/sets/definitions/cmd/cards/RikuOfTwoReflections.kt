package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RikuOfTwoReflections = card("Riku of Two Reflections") {
    manaCost = "{2}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast an instant or sorcery spell, you may pay {U}{R}. If you do, copy that spell. " +
        "You may choose new targets for the copy.\n" +
        "Whenever another nontoken creature you control enters, you may pay {G}{U}. If you do, create a " +
        "token that's a copy of that creature."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.MayPay(
            ManaCost.parse("{U}{R}"),
            Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity)
        )
    }
    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.nontoken().youControl()).enters()
        effect = Effects.MayPay(
            ManaCost.parse("{G}{U}"),
            Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "220"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/716d0b3b-bac9-4fb8-882e-bd6171864043.jpg?1783941169"
        ruling("2011-09-22", "If the copied spell is modal (that is, it says “Choose one —” or the like), the copy has the same mode as the original spell. You can't choose a different one.")
        ruling("2011-09-22", "The copiable values of the token's characteristics are the same as the copiable values of the characteristics of the creature it's copying.")
        ruling("2011-09-22", "If the creature had {X} in its mana cost, X must be 0. Note this is different from an {X} found in the mana cost of a copied spell.")
        ruling("2011-09-22", "If the creature that caused Riku's second ability to trigger has already left the battlefield by the time the ability resolves, you can still pay {G}{U}. If you do, you'll still put a token onto the battlefield. That token has the copiable values of the characteristics of that creature as it last existed on the battlefield.")
        ruling("2011-09-22", "If the copied spell has {X} in its mana cost, the value of X is copied.")
        ruling("2011-09-22", "Each time the first ability triggers, you can pay {U}{R} only one time to get one copy of the spell. Each time the second ability triggers, you can pay {G}{U} only one time to get one token.")
        ruling("2011-09-22", "As the token is created, it checks the printed values of the creature it's copying, as well as any copy effects that have been applied to it.")
        ruling("2011-09-22", "If the spell that caused Riku's first ability to trigger has left the stack by the time the ability resolves, you can still pay {U}{R}. If you do, you'll copy the spell as it last existed on the stack.")
        ruling("2011-09-22", "You can't pay any additional costs for the copy. However, effects based on any additional costs paid for the original spell are copied as though those same costs were paid for the copy. Notably, if the original spell was kicked (or kicked a certain number of times), the copy will also be kicked (or kicked that many times).")
        ruling("2011-09-22", "Riku's first ability triggers whenever you cast any instant or sorcery spell, regardless of whether that spell has targets.")
    }
}
