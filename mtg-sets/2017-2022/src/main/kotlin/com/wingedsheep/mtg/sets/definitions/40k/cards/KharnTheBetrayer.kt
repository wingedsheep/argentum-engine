package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KharnTheBetrayer = card("Khârn the Betrayer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Astartes Berserker"
    power = 5
    toughness = 1
    oracleText = "Berzerker — Khârn the Betrayer attacks or blocks each combat if able.\n" +
        "Sigil of Corruption — When you lose control of Khârn the Betrayer, draw two cards.\n" +
        "The Betrayer — If damage would be dealt to Khârn the Betrayer, prevent that damage and an " +
        "opponent of your choice gains control of it."

    staticAbility {
        ability = MustAttack()
    }

    staticAbility {
        ability = MustBlock()
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.controlChanges(ControlChangeDirection.LOST))
        effect = Effects.DrawCards(2)
    }

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
            onPrevented = Effects.ChooseOpponent() then
                Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79★"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e05c133-ff44-446f-95f7-44aa9fbf4923.jpg?1783920889"
        ruling("2022-10-07", "An opponent gaining control of it is part of the replacement effect and happens immediately, even if you are in the middle of resolving the spell or ability and it has more instructions to perform after taking damage.")
        ruling("2022-10-07", "In some cases, a single spell or ability will deal damage to this creature multiple times during its resolution. In that case, a new player gains control of it each time, its ability triggers once each time, and the appropriate players control those triggers. After that spell or ability is done resolving, all of those triggers are put onto the stack in turn order, starting with the active player (or the next player in turn order if the active player isn't involved). Usually, this means that the cards are drawn in a different order than the control-changing effects took place.")
        ruling("2022-10-07", "In contrast, the Sigil of Corruption ability is a triggered ability, and it won't go onto the stack until after the spell or ability that tried to deal damage finishes resolving.")
        ruling("2022-10-07", "You lose control of Khârn the Betrayer when it leaves the battlefield or another player gains control of it.")
    }
}
