package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantPhaseIn
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val DiscipleOfCaelusNin = card("Disciple of Caelus Nin") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "When this creature enters, starting with you, each player chooses up to five permanents they " +
        "control. All permanents other than this creature that weren't chosen this way phase out.\n" +
        "Permanents can't phase in."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachStartingWithYou) {
                val permanents = gather(CardSource.BattlefieldMatching(GameObjectFilter.Permanent, Player.You))
                chooseUpTo(5, permanents, prompt = "Choose up to five permanents to keep phased in")
            }
            val others = gather(CardSource.BattlefieldMatching(GameObjectFilter.Permanent, excludeSelf = true))
            run(Effects.PhaseOutCollection(exclude(others, chosen)))
        }
    }

    staticAbility {
        ability = CantPhaseIn
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f60b6143-ffc4-47d4-9e30-edf1f576b6ef.jpg?1783919717"
        ruling("2022-10-14", "Any one-shot effects that are waiting “until [this] leaves the battlefield,” such as that of Banisher Priest, won’t happen when a permanent phases out.")
        ruling("2022-10-14", "While a permanent is phased out, it’s treated as though it doesn’t exist. It can’t be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can’t trigger, it can’t attack or block, and so on.")
        ruling("2022-10-14", "The last ability means that no permanents phase in under any player’s control as long as Disciple of Caelus Nin is on the battlefield. This includes permanents that phase out in ways other than the first ability, and even permanents that are phased out already when it enters the battlefield. Once it leaves the battlefield, each phased out permanent will phase in normally during its controller’s untap step, with one exception (see below).")
        ruling("2022-10-14", "Any continuous effects with a “for as long as” duration, such as that of Vodalian Mindsinger, ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2022-10-14", "If an effect causes a permanent to phase out “until” some event occurs, and that event occurs while Disciple of Caelus Nin is still on the battlefield, the phased out permanent stays phased out forever.")
        ruling("2022-10-14", "If Disciple of Caelus Nin itself phases out, other phased out permanents can phase back in normally while it is phased out. During its controller’s untap step, Caelus Nin and all other phased out permanents that player controls phase in at the same time.")
        ruling("2022-10-14", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2022-10-14", "Phasing out doesn’t cause any “leaves the battlefield” abilities to trigger. Similarly, phasing in won’t cause any “enters the battlefield” abilities to trigger.")
        ruling("2022-10-14", "Each Aura and Equipment attached to a permanent that’s phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
    }
}
