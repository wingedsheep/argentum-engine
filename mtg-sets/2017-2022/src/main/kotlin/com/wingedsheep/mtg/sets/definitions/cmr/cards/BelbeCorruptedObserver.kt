package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BelbeCorruptedObserver = card("Belbe, Corrupted Observer") {
    manaCost = "{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Phyrexian Zombie Elf"
    power = 2
    toughness = 2
    oracleText = "At the beginning of each postcombat main phase, the active player adds {C}{C} for each of your " +
        "opponents who lost life this turn. (Damage causes loss of life.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.POSTCOMBAT_MAIN)
        effect = Effects.AddColorlessMana(
            DynamicAmounts.opponentsWhoLostLifeThisTurn() * 2,
            recipient = EffectTarget.PlayerRef(Player.ActivePlayer),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "270"
        artist = "Igor Kieryluk"
        flavorText = "\"Those who wish to become evincar must first cast off the shackles of compassion.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4427e73-8c60-490d-8ae3-53e872a5163e.jpg?1783928776"
        ruling("2020-11-10", "If an opponent lost life and subsequently lost the game, Belbe's triggered ability still counts that player to determine how much mana to add.")
        ruling("2020-11-10", "If an opponent loses life before their own postcombat main phase, Belbe will reward their suffering with mana.")
        ruling("2020-11-10", "If an effect creates an additional combat phase in a turn, it may also create an additional main phase after that combat phase. Belbe's ability triggers at the beginning of each of these postcombat main phases.")
    }
}
