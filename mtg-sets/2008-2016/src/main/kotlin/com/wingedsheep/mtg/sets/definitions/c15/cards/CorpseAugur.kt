package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CorpseAugur = card("Corpse Augur") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    power = 4
    toughness = 2
    oracleText = "When this creature dies, you draw X cards and you lose X life, where X is the number of creature " +
        "cards in target player's graveyard."

    triggeredAbility {
        trigger = Triggers.self.dies()
        target(Targets.Player)
        val count = DynamicAmounts.storedNumber("creatures")
        effect = Effects.StoreNumber("creatures", DynamicAmounts.creatureCardsInYourGraveyard(Player.TargetPlayer)) then
            Effects.DrawCards(count) then Effects.LoseLife(count, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Scott M. Fischer"
        flavorText = "Even when the flesh grows cold, knowledge waits in the bones for a master to release it."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b8443d5-8135-4a91-ba4a-6294fff2d43c.jpg?1783938114"
        ruling("2015-11-04", "You choose the target player as the ability goes on the stack, but you determine the value of X as that ability resolves. If you target yourself and Corpse Augur is still in the graveyard, its ability will count itself.")
    }
}
