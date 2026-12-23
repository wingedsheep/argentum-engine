package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ForsakenWastes = card("Forsaken Wastes") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "World Enchantment"
    oracleText = "Players can't gain life.\n" +
        "At the beginning of each player's upkeep, that player loses 1 life.\n" +
        "Whenever this enchantment becomes the target of a spell, that spell's controller loses 5 life."

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(spellsOnly = true)
        effect = Effects.LoseLife(5, EffectTarget.PlayerRef(Player.ControllerOfCause))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9dbfc7c-164d-47b8-8f05-987864fca89b.jpg?1783947093"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2008-05-01", "If a cost includes life gain (like Invigorate's alternative cost does), that cost can't be paid.")
        ruling("2008-05-01", "Effects that would replace gaining life with some other effect won't be able to do anything because it's impossible for players to gain life.")
        ruling("2008-05-01", "Effects that replace an event with gaining life (like Words of Worship's effect does) will end up replacing the event with nothing.")
        ruling("2008-05-01", "If an effect says to set your life total to a certain number, and that number is higher than your current life total, that effect will normally cause you to gain life equal to the difference. With Forsaken Wastes on the battlefield, that part of the effect won't do anything. (If the number is lower than your current life total, the effect will work as normal.)")
        ruling("2004-10-04", "The loss of life from targeting this card does not work until after this card enters, so you can counter it without losing life.")
    }
}
