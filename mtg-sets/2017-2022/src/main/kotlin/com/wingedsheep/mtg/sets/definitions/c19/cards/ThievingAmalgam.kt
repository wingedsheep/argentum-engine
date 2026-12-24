package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThievingAmalgam = card("Thieving Amalgam") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ape Snake"
    power = 6
    toughness = 7
    oracleText = "At the beginning of each opponent's upkeep, you manifest the top card of that player's library. " +
        "(Put it onto the battlefield face down as a 2/2 creature. Turn it face up any time for its mana " +
        "cost if it's a creature card.)\n" +
        "Whenever a creature you control but don't own dies, its owner loses 2 life and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
            move(top, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), faceDown = FaceDownMode.MANIFEST)
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().youDontOwn()).dies()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.OwnerOf("that creature", EffectTarget.TriggeringEntity))) then
            Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06ed7c94-ed3c-427a-b62a-32e91e054671.jpg?1783932807"
        ruling("2019-08-23", "Your opponents can't look at the card they own that you manifested.")
        ruling("2019-08-23", "If a creature you control but don't own dies at the same time that its owner leaves the game, Thieving Amalgam's last ability triggers. No player loses 2 life, but you gain 2 life.")
        ruling("2019-08-23", "In the Commander variant, you can produce mana that isn't of your commander's color identity if an effect lets you produce mana of that color or mana of any color, even though those symbols can't appear on cards in your deck. You may be able to turn a manifested creature card face up this way if it's not the same colors as your commander.")
        ruling("2019-08-23", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, the creatures you manifested with Thieving Amalgam's triggered ability are exiled.")
        ruling("2019-08-23", "If a creature you control but don't own dies at the same time that your life total becomes 0 or less, you lose the game before Thieving Amalgam's last ability can save you.")
    }
}
