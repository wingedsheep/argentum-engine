package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ninjutsu
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val OrochiSoulReaver = card("Orochi Soul-Reaver") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Snake Ninja Rogue"
    power = 5
    toughness = 4
    oracleText = "Ninjutsu {3}{B} ({3}{B}, Return an unblocked attacker you control to hand: Put this card onto the " +
        "battlefield from your hand tapped and attacking.)\n" +
        "Whenever one or more creatures you control deal combat damage to a player, create a Treasure " +
        "token and manifest the top card of that player's library. (Put it onto the battlefield face down " +
        "as a 2/2 creature. Turn it face up any time for its mana cost if it's a creature card.)"

    ninjutsu("{3}{B}")

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.CreateTreasure() then Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, player = Player.TriggeringPlayer))
            move(top, CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = FaceDownMode.MANIFEST)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Bram Sels"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec8f372a-d8c7-4f5d-a91d-ec7e5eb17104.jpg?1783911966"
        ruling("2024-04-12", "The ninjutsu ability can be activated only after blockers have been declared. Before then, attacking creatures are neither blocked nor unblocked.")
        ruling("2024-04-12", "Although the Ninja is attacking, it was never declared as an attacking creature (for purposes of abilities that trigger whenever a creature attacks, for example).")
        ruling("2024-04-12", "As you activate a ninjutsu ability, you reveal the Ninja card in your hand and return the attacking creature to its owner’s hand. The Ninja card stays revealed and isn’t put onto the battlefield until the ability resolves. If it leaves your hand before then, it won’t enter the battlefield at all.")
        ruling("2024-04-12", "The creature with ninjutsu enters the battlefield attacking the same player, planeswalker, or battle that the returned creature was attacking. This is a rule specific to ninjutsu; in other cases, when a creature is put onto the battlefield attacking, that creature’s controller chooses which player, planeswalker, or battle it’s attacking.")
        ruling("2024-04-12", "Your opponents can’t look at the card they own that you manifested.")
        ruling("2024-04-12", "If a creature in combat has first strike or double strike, you can activate the ninjutsu ability during the first-strike combat damage step. The Ninja will deal combat damage during the regular combat damage step, even if it has first strike.")
        ruling("2024-04-12", "The ninjutsu ability can be activated during the declare blockers step, combat damage step, or end of combat step. In most cases (see below), if you wait until the combat damage step or end of combat step, it will be after combat damage has been dealt, so the Ninja won’t deal combat damage.")
    }
}
