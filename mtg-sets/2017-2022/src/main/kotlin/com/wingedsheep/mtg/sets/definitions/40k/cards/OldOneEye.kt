package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OldOneEye = card("Old One Eye") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Tyranid"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Other creatures you control have trample.\n" +
        "When Old One Eye enters, create a 5/5 green Tyranid creature token.\n" +
        "Fast Healing — At the beginning of your first main phase, you may discard two cards. If you do, " +
        "return this card from your graveyard to your hand."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = 1,
            creatureTypes = setOf("Tyranid"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/2/1/21afb029-9aef-4e6e-a646-3343605b4bb7.jpg?1783920658"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.If(
            Conditions.CardsInHandAtLeast(2),
            Effects.May(Effects.IfYouDo(Effects.Discard(2), Effects.ReturnToHandFromGraveyard(EffectTarget.Self)))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96★"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/214a778a-61d5-4bbe-b0e1-e9eb542f441d.jpg?1783920872"
        ruling("2022-10-07", "Old One-Eye's Fast Healing ability only triggers if it is in your graveyard at the beginning of your precombat main phase.")
        ruling("2022-10-07", "Opponents may respond to the Fast Healing ability after it goes on the stack, but they don't get the chance to cast spells or activate abilities between the time you have chosen to discard two cards and the time Old One-Eye is returned to your hand.")
    }
}
