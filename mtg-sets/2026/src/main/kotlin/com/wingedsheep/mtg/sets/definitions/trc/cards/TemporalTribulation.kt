package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TemporalTribulation = card("Temporal Tribulation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Exile two target permanents you control. Return those cards to the battlefield under their " +
        "owner's control at the beginning of the next end step.\n" +
        "Flashback {5}{U} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    keywordAbility(KeywordAbility.flashback("{5}{U}"))

    spell {
        targets(TargetFilter(GameObjectFilter.Permanent.youControl()), count = 2)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Nikki Dawes"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb698205-d546-4c69-8594-d9a096b4f92b.jpg?1793156091"
        ruling("2026-10-07", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2026-10-07", "Auras attached to the exiled permanents will be put into their owners' graveyards. Equipment attached to the exiled permanents will become unattached and remain on the battlefield. Any counters on the exiled permanents will cease to exist. Once each exiled permanent returns, it's considered a new object with no relation to the object that it was.")
        ruling("2026-10-07", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2026-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2026-10-07", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2026-10-07", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2026-10-07", "\"Flashback [cost]\" means \"You may cast this card from your graveyard if the resulting spell is an instant or sorcery spell by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
    }
}
