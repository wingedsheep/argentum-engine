package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InnocuousResearcher = card("Innocuous Researcher") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Detective"
    power = 3
    toughness = 4
    oracleText = "Parley — Whenever this creature attacks, each player reveals the top card of their library. For " +
        "each nonland card revealed this way, you investigate. Then each player draws a card.\n" +
        "At the beginning of your end step, you may untap all lands you control. If you do, you can't cast " +
        "spells until your next turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, Player.Each), revealed = true)
            run(Effects.Investigate(filter(revealed, GameObjectFilter.Nonland).count))
            run(Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1)))
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        optional = true
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Land.youControl()), Effects.Untap(EffectTarget.IterationEntity)) then
            Effects.CantCastSpells(EffectTarget.Controller, Duration.UntilYourNextTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84039704-d7c9-46fd-987e-4b93f812e803.jpg?1783913040"
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won’t resolve. You won’t create any Clue tokens.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it’s never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth’s activated ability.")
        ruling("2024-02-02", "You can’t sacrifice a Clue to pay multiple costs. For example, you can’t sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth’s ability.")
        ruling("2024-02-02", "Except in some very unusual cases, the card each player reveals is the one they’ll draw.")
        ruling("2024-02-02", "There’s no window for you to cast spells after untapping all lands you control but before the “you can’t cast spells” portion of Innocuous Researcher’s last ability takes effect. Once that ability resolves, it doesn’t matter whether Innocuous Researcher stays on the battlefield; you’ll still be unable to cast spells until your next turn begins.")
        ruling("2024-02-02", "Some abilities trigger “whenever you sacrifice a Clue”. Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue’s activated ability.")
    }
}
