package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ActOfAuthority = card("Act of Authority") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you may exile target artifact or enchantment.\n" +
        "At the beginning of your upkeep, you may exile target artifact or enchantment. If you do, its " +
        "controller gains control of this enchantment."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.May(Effects.Exile(permanent))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.May(
            Effects.Pipeline {
                val recipient = storePlayer(Player.ControllerOf("target artifact or enchantment"))
                run(Effects.Exile(permanent))
                run(Effects.GiveControl(EffectTarget.Self, recipient.asTarget))
            },
            prompt = "Exile that permanent and give its controller control of Act of Authority?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Véronique Meignaud"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e107bd35-eddd-40f7-aea8-3a1eec3363c0.jpg?1783939693"
        ruling("2013-10-17", "For either ability, if you are the only player who controls an artifact or enchantment, you must choose one of them as the target. However, you may choose to not exile it when the ability resolves.")
        ruling("2013-10-17", "If you choose to not exile a permanent with the second ability, you'll retain control of Act of Authority.")
    }
}
