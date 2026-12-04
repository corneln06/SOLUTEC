using Microsoft.JSInterop;

namespace Solutec.Frontend.Tests.Fakes;

public class FakeJsRuntime : IJSRuntime
{
    public Dictionary<string, string> SessionStorage { get; } = new();

    public ValueTask<TValue> InvokeAsync<TValue>(string identifier, object?[]? args)
    {
        if (identifier == "sessionStorage.setItem")
        {
            SessionStorage[(string)args![0]!] = (string)args[1]!;
            return ValueTask.FromResult(default(TValue)!);
        }

        if (identifier == "sessionStorage.getItem")
        {
            SessionStorage.TryGetValue((string)args![0]!, out string? value);
            return ValueTask.FromResult((TValue)(object?)value!);
        }

        throw new NotSupportedException(identifier);
    }

    public ValueTask<TValue> InvokeAsync<TValue>(string identifier, CancellationToken cancellationToken, object?[]? args)
    {
        return InvokeAsync<TValue>(identifier, args);
    }
}
