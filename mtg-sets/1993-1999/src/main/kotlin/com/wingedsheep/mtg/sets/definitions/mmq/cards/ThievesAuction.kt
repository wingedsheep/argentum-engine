package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThievesAuction = card("Thieves' Auction") {
    manaCost = "{4}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile all nontoken permanents. Starting with you, each player chooses one of the exiled cards and " +
        "puts it onto the battlefield tapped under their control. Repeat this process until all cards " +
        "exiled this way have been chosen."

    spell {
        effect = Effects.Pipeline {
            val auction = gather(GameObjectFilter.Permanent.nontoken())
            exile(auction)
            repeatProcess {
                val returned = forEachPlayerAccumulating(Player.EachStartingWithYou) {
                    val available = filter(auction, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
                    val choice = chooseExactly(1, from = available, prompt = "Choose a permanent to put onto the battlefield tapped")
                    move(choice, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                    filter(choice, GameObjectFilter.Any.onBattlefield())
                }
                // An unattachable Aura may be chosen again. Even a round with no
                // successful entries cannot end the auction while non-Auras remain.
                val inExile = GameObjectFilter.Any.currentlyIn(Zone.EXILE)
                val auras = filter(auction, inExile.withSubtype(Subtype.AURA))
                val attachable = forEachPlayerAccumulating(Player.Each) {
                    forEachInCollectionAccumulating(auras) {
                        storeEntity(onlyIf = Conditions.AnyPlayerControls(
                            GameObjectFilter.Permanent.couldHost(EffectTarget.IterationEntity)
                        ))
                    }
                }
                RepeatCondition.WhileCondition(Conditions.Any(
                    Conditions.CollectionContainsMatch(returned),
                    whenMatches(attachable),
                    whenMatches(auction, inExile.notSubtype(Subtype.AURA))
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Kevin Murphy"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5708c87-108d-4ba1-a1e9-e83cb9b16b6c.jpg?1783945932"
        ruling("2005-08-01", "If you choose an Aura, you can put it on any permanent it can legally enchant. If there is nothing it can legally enchant, it remains exiled, and it can still be chosen by you or another player later in the auction. If there comes a point where only Auras and no legal permanents left, they stay exiled permanently.")
        ruling("2004-10-04", "In multi-player games, it affects all players and players make choices in turn order.")
        ruling("2004-10-04", "An Aura put onto the battlefield this way does not target the permanent it is placed upon.")
        ruling("2004-10-04", "Triggers from the permanents leaving the battlefield and then being put back onto the battlefield are not put on the stack until the entire effect is done.")
        ruling("2004-10-04", "You can’t pick a card that can’t legally be returned to the battlefield. If there are no cards that can be legally returned, then you can’t pick one.")
    }
}
