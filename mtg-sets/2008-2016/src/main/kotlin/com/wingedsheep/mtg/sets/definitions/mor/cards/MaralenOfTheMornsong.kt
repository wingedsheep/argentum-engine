package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDraw
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Maralen of the Mornsong — Morningtide #65
 * {1}{B}{B} · Legendary Creature — Elf Wizard · 2/3
 *
 * Players can't draw cards.
 * At the beginning of each player's draw step, that player loses 3 life, searches their library for
 * a card, puts it into their hand, then shuffles.
 *
 * Mornsong Aria's shape: `PreventDraw` over every player's draws, and a draw-step trigger whose
 * life loss, search, choice and shuffle all belong to the draw-step player (`TriggeringPlayer`), not
 * Maralen's controller. Mandatory (ruling): no "may", and the search finds a card unless the library
 * is empty.
 */
val MaralenOfTheMornsong = card("Maralen of the Mornsong") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Elf Wizard"
    power = 2
    toughness = 3
    oracleText = "Players can't draw cards.\n" +
        "At the beginning of each player's draw step, that player loses 3 life, searches their library for a card, puts it into their hand, then shuffles."

    replacementEffect(PreventDraw(appliesTo = EventPattern.DrawEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.DRAW)
        effect = Effects.LoseLife(3, target = EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
            Effects.Pipeline {
                val searchable = gather(
                    CardSource.FromZone(Zone.LIBRARY, Player.TriggeringPlayer, GameObjectFilter.Any),
                    search = true,
                    searcher = Player.TriggeringPlayer
                )
                val found = chooseExactly(
                    1,
                    from = searchable,
                    chooser = Chooser.TriggeringPlayer,
                    prompt = "Search your library for a card",
                    selectedLabel = "Put into hand"
                )
                toHand(found, Player.TriggeringPlayer)
                run(Effects.ShuffleLibrary(target = EffectTarget.PlayerRef(Player.TriggeringPlayer)))
                run(EmitLibrarySearchedEventEffect)
            }
        description = "At the beginning of each player's draw step, that player loses 3 life, searches their " +
            "library for a card, puts it into their hand, then shuffles."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Mark Zug"
        flavorText = "Maralen sent Veesa, Endry, and Iliona—the Vendilion clique—on the gravest of tasks."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba98d363-194b-4bc0-b9fe-987c498ab6fa.jpg?1783942792"
        ruling("2008-04-01", "Maralen prevents players from drawing cards for any reason, including as a cost, as an effect, and as a result of the \"draw a card\" turn-based action during the draw step.")
        ruling("2008-04-01", "While Maralen is on the battlefield, no player can lose the game due to being instructed to draw a card with an empty library.")
        ruling("2008-04-01", "The effect of the triggered ability is mandatory. The life loss isn't a payment; you'll lose 3 life even if you have 3 or less life left. Unless your library is empty, you must put a card from your library into your hand.")
    }
}
