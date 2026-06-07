type ApiErrorData = {
  message?: unknown;
  error?: unknown;
};

type ApiErrorResponse = {
  response?: {
    status?: number;
    data?: ApiErrorData;
  };
};

export function getApiErrorMessage(error: unknown, fallback = "Não foi possível concluir a operação.") {
  if (typeof error !== "object" || error === null || !("response" in error)) {
    return fallback;
  }

  const apiError = error as ApiErrorResponse;
  const message = apiError.response?.data?.message;

  if (typeof message === "string" && message.trim()) {
    return message;
  }

  const errorTitle = apiError.response?.data?.error;
  if (typeof errorTitle === "string" && errorTitle.trim()) {
    return errorTitle;
  }

  switch (apiError.response?.status) {
    case 400:
      return "Revise os dados enviados e tente novamente.";
    case 401:
      return "Sessão expirada. Faça login novamente.";
    case 403:
      return "Este recurso não está disponível para o seu acesso atual.";
    case 404:
      return "Recurso não encontrado.";
    case 500:
      return "Erro interno no servidor.";
    default:
      return fallback;
  }
}
