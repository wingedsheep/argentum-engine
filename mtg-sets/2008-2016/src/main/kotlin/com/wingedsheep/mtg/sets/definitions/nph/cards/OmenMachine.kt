package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDraw
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Omen Machine — New Phyrexia #148
 * {6} · Artifact · Rare
 *
 * Players can't draw cards.
 * At the beginning of each player's draw step, that player exiles the top card of their library.
 * If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it
 * without paying its mana cost if able.
 *
 * "Players can't draw cards" is Mornsong Aria's `PreventDraw` over every player's draws. The
 * trigger is done entirely by the draw-step player, not Omen Machine's controller, so the body runs
 * under `ForEachPlayer(Player.TriggeringPlayer)` (Possibility Storm's shape): `Player.You`, the
 * land's controller and the free cast's caster all rebind to that player. Neither branch is
 * optional (ruling): a land goes onto the battlefield (not a land play), and a nonland card is cast
 * if able: `chooseSpell(required = true)` picks the spell it is cast as — a split half, an
 * Adventure, a modal back face, among the faces that could be cast — and the bare
 * `CastFromCollectionWithoutPayingCost` (no `May`) casts it during the trigger's resolution,
 * ignoring timing. A card with no castable face (no legal target for a required slot, a cast
 * prohibition) simply stays in exile.
 */
val OmenMachine = card("Omen Machine") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Players can't draw cards.\n" +
        "At the beginning of each player's draw step, that player exiles the top card of their library. " +
        "If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it " +
        "without paying its mana cost if able."

    replacementEffect(PreventDraw(appliesTo = EventPattern.DrawEvent(player = Player.Each)))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.DRAW)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1))
                exile(top)
                move(top, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), filter = GameObjectFilter.Land)
                val nonland = filter(top, GameObjectFilter.Nonland)
                val spell = chooseSpell(nonland, required = true)
                run(Effects.CastFromCollectionWithoutPayingCost(spell))
            }
        )
        description = "At the beginning of each player's draw step, that player exiles the top card of their " +
            "library. If it's a land card, the player puts it onto the battlefield. Otherwise, the player " +
            "casts it without paying its mana cost if able."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff4e35f-2a82-4d3c-86c5-ae05a5abc4d7.jpg?1783941293"
        ruling("2011-06-01", "Putting the land onto the battlefield or casting the card is not optional.")
        ruling("2011-06-01", "If the player is unable to put the land onto the battlefield (this is rare) or cast the spell (perhaps because there are no legal targets available) as the triggered ability of Omen Machine resolves, the card simply remains in exile.")
    }
}
